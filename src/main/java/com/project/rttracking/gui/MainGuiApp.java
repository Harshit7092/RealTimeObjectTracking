package com.project.rttracking.gui;

import com.project.rttracking.dao.DetectedObjectDAO;
import com.project.rttracking.dao.DetectionSessionDAO;
import com.project.rttracking.model.DetectionSession;
import com.project.rttracking.model.DetectedObject;
import com.project.rttracking.threads.CaptureTaskOpenCV;
import com.project.rttracking.utils.OpenCVUtils;
import com.project.rttracking.detection.OpenCVColorDetector;
import org.opencv.core.Mat;
import org.opencv.core.Scalar;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class MainGuiApp extends JFrame {

    private final VideoPanel videoPanel = new VideoPanel();
    private final DetectionTableModel tableModel = new DetectionTableModel();
    private final JTable detectionTable = new JTable(tableModel);

    private final JButton btnStart = new JButton("Start");
    private final JButton btnStop = new JButton("Stop");
    private final JButton btnStartSession = new JButton("New Session");
    private final JComboBox<Integer> cameraSelect = new JComboBox<>(new Integer[] {0,1,2});
    private final JLabel lblStatus = new JLabel("Idle");

    private final JSlider sHlow = new JSlider(0, 179, 35);
    private final JSlider sSlow = new JSlider(0, 255, 80);
    private final JSlider sVlow = new JSlider(0, 255, 80);
    private final JSlider sHhigh = new JSlider(0, 179, 85);
    private final JSlider sShigh = new JSlider(0, 255, 255);
    private final JSlider sVhigh = new JSlider(0, 255, 255);

    // threads & queues
    private BlockingQueue<Mat> matQueue;
    private Thread captureThread;
    private CaptureTaskOpenCV captureTask;
    private volatile boolean running = false;
    private Long currentSessionId = null;

    // DB/DAO
    private final DetectionSessionDAO sessionDAO = new DetectionSessionDAO();
    private final DetectedObjectDAO detectedObjectDAO = new DetectedObjectDAO();

    public MainGuiApp() {
        super("Realtime Object Detection - GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initLayout();
        attachListeners();
        pack();
        setLocationRelativeTo(null);
    }

    private void initLayout() {
        // left: video panel
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(videoPanel, BorderLayout.CENTER);
        leftPanel.add(lblStatus, BorderLayout.SOUTH);

        // right: controls and table
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBorder(BorderFactory.createTitledBorder("Controls"));

        JPanel camRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        camRow.add(new JLabel("Camera:"));
        camRow.add(cameraSelect);
        camRow.add(btnStart);
        camRow.add(btnStop);
        camRow.add(btnStartSession);
        controls.add(camRow);

        controls.add(new JLabel("HSV Low / High (H 0-179, S 0-255, V 0-255)"));
        controls.add(makeSliderPanel("H Low", sHlow));
        controls.add(makeSliderPanel("S Low", sSlow));
        controls.add(makeSliderPanel("V Low", sVlow));
        controls.add(makeSliderPanel("H High", sHhigh));
        controls.add(makeSliderPanel("S High", sShigh));
        controls.add(makeSliderPanel("V High", sVhigh));

        // table area
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Detections (most recent)"));
        detectionTable.setFillsViewportHeight(true);
        tablePanel.add(new JScrollPane(detectionTable), BorderLayout.CENTER);

        // put together
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, controls);
        split.setResizeWeight(0.7);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(split, BorderLayout.CENTER);
        getContentPane().add(tablePanel, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(1100, 700));
    }

    private JPanel makeSliderPanel(String label, JSlider slider) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel(label), BorderLayout.WEST);
        slider.setMajorTickSpacing(Math.max(1, slider.getMaximum() / 5));
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        p.add(slider, BorderLayout.CENTER);
        return p;
    }

    private void attachListeners() {
        btnStart.addActionListener(e -> startCamera());
        btnStop.addActionListener(e -> stopCamera());
        btnStartSession.addActionListener(e -> createSession());

        // on window close, stop threads
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                stopCamera();
            }
        });

        // adjust sliders triggers nothing immediate; detection uses current slider values each frame
    }

    private void createSession() {
        try {
            DetectionSession session = new DetectionSession("GUI Session");
            currentSessionId = sessionDAO.save(session);
            lblStatus.setText("Session ID: " + currentSessionId);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Cannot create session: " + ex.getMessage());
        }
    }

    private void startCamera() {
        if (running) return;
        running = true;
        matQueue = new ArrayBlockingQueue<>(5);
        int camIndex = (Integer) cameraSelect.getSelectedItem();

        // Make sure OpenCV native library loaded
        try {
            OpenCVUtils.loadNative(null); // rely on VM options
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(this, "Native OpenCV load failed: " + t.getMessage());
            running = false;
            return;
        }

        captureTask = new CaptureTaskOpenCV(matQueue, camIndex);
        captureThread = new Thread(captureTask, "CaptureThread");
        captureThread.start();

        // detection & UI updater thread
        Thread processor = new Thread(() -> {
            // create detector with current slider values
            while (running) {
                try {
                    Mat mat = matQueue.take();
                    if (mat == null) continue;

                    // build HSV scalars from sliders
                    Scalar low = new Scalar(sHlow.getValue(), sSlow.getValue(), sVlow.getValue());
                    Scalar high = new Scalar(sHhigh.getValue(), sShigh.getValue(), sVhigh.getValue());

                    OpenCVColorDetector detector = new OpenCVColorDetector(low, high, 500); // min area small
                    List<DetectedObject> detected = detector.detect(mat, currentSessionId);

                    // save detections asynchronously (but keep simple: save inline)
                    for (DetectedObject d : detected) {
                        try {
                            detectedObjectDAO.save(d);
                            tableModel.add(d);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }

                    // convert to BufferedImage for UI
                    BufferedImage img = OpenCVUtils.matToBufferedImage(mat);
                    videoPanel.setBoxes(detected);
                    videoPanel.setImage(img);

                    Thread.sleep(30);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            System.out.println("Processor thread exiting");
        }, "ProcessorThread");
        processor.setDaemon(true);
        processor.start();

        lblStatus.setText("Running (cam " + camIndex + ")");
    }

    private void stopCamera() {
        if (!running) return;
        running = false;
        if (captureTask != null) captureTask.stop();
        if (captureThread != null) captureThread.interrupt();
        lblStatus.setText("Stopped");
    }

    // Entry point for GUI app
    public static void main(String[] args) {
        // Ensure OpenCV native will be loaded via VM options (or explicitly set path)
        SwingUtilities.invokeLater(() -> {
            MainGuiApp win = new MainGuiApp();
            win.setVisible(true);
        });
    }
}
