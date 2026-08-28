package com.pdfqa.ui;

import com.pdfqa.config.Config;
import com.pdfqa.model.Document;
import com.pdfqa.service.RAGService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;

public class RAGApplication extends JFrame {

    private final RAGService ragService;

    private final JLabel selectedFileLabel;
    private final JButton choosePdfButton;
    private final JButton indexPdfButton;
    private final JButton askButton;

    private final JTextArea questionArea;
    private final JTextArea answerArea;

    private File selectedPdf;

    public RAGApplication(RAGService ragService) {

        this.ragService = ragService;

        setTitle("Java PDF RAG");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(750, 550));
        setLocationRelativeTo(null);

        selectedFileLabel =
                new JLabel("No PDF selected.");

        choosePdfButton =
                new JButton("Choose PDF");

        indexPdfButton =
                new JButton("Index PDF");

        askButton =
                new JButton("Ask Question");

        questionArea =
                new JTextArea(4, 60);

        answerArea =
                new JTextArea(15, 60);

        buildUserInterface();
        registerEventHandlers();
    }

    private void buildUserInterface() {

        JPanel mainPanel =
                new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15,
                        15,
                        15,
                        15
                )
        );

        JLabel titleLabel =
                new JLabel("Java PDF RAG");

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        24
                )
        );

        JLabel subtitleLabel =
                new JLabel(
                        "Upload a PDF and ask questions about its content."
                );

        JPanel headerPanel =
                new JPanel(
                        new BorderLayout(5, 5)
                );

        headerPanel.add(
                titleLabel,
                BorderLayout.NORTH
        );

        headerPanel.add(
                subtitleLabel,
                BorderLayout.CENTER
        );

        mainPanel.add(
                headerPanel,
                BorderLayout.NORTH
        );

        JPanel contentPanel =
                new JPanel(
                        new GridBagLayout()
                );

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.insets =
                new Insets(8, 8, 8, 8);

        gbc.fill =
                GridBagConstraints.HORIZONTAL;

        gbc.weightx = 1.0;

        // --------------------------------------------------------
        // PDF section
        // --------------------------------------------------------

        JLabel pdfLabel =
                new JLabel("PDF Document");

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;

        contentPanel.add(
                pdfLabel,
                gbc
        );

        gbc.gridx = 1;
        gbc.gridwidth = 2;

        contentPanel.add(
                selectedFileLabel,
                gbc
        );

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 1;

        contentPanel.add(
                choosePdfButton,
                gbc
        );

        gbc.gridx = 2;

        contentPanel.add(
                indexPdfButton,
                gbc
        );

        // --------------------------------------------------------
        // Question section
        // --------------------------------------------------------

        JLabel questionLabel =
                new JLabel("Question");

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;

        contentPanel.add(
                questionLabel,
                gbc
        );

        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);

        JScrollPane questionScrollPane =
                new JScrollPane(questionArea);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.15;

        contentPanel.add(
                questionScrollPane,
                gbc
        );

        gbc.fill =
                GridBagConstraints.HORIZONTAL;

        gbc.weighty = 0;

        JPanel askPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT
                        )
                );

        askPanel.add(askButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;

        contentPanel.add(
                askPanel,
                gbc
        );

        // --------------------------------------------------------
        // Answer section
        // --------------------------------------------------------

        JLabel answerLabel =
                new JLabel("Answer");

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 3;

        contentPanel.add(
                answerLabel,
                gbc
        );

        answerArea.setLineWrap(true);
        answerArea.setWrapStyleWord(true);
        answerArea.setEditable(false);

        JScrollPane answerScrollPane =
                new JScrollPane(answerArea);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        contentPanel.add(
                answerScrollPane,
                gbc
        );

        mainPanel.add(
                contentPanel,
                BorderLayout.CENTER
        );

        setContentPane(mainPanel);

        indexPdfButton.setEnabled(false);
        askButton.setEnabled(true);
    }

    private void registerEventHandlers() {

        choosePdfButton.addActionListener(
                event -> choosePdf()
        );

        indexPdfButton.addActionListener(
                event -> indexPdf()
        );

        askButton.addActionListener(
                event -> askQuestion()
        );
    }

    private void choosePdf() {

        JFileChooser fileChooser =
                new JFileChooser();

        fileChooser.setDialogTitle(
                "Select PDF Document"
        );

        fileChooser.setFileSelectionMode(
                JFileChooser.FILES_ONLY
        );

        int result =
                fileChooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file =
                fileChooser.getSelectedFile();

        if (!file.getName()
                .toLowerCase()
                .endsWith(".pdf")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a PDF file.",
                    "Invalid File",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        selectedPdf = file;

        selectedFileLabel.setText(
                file.getName()
        );

        indexPdfButton.setEnabled(true);

        answerArea.setText("");
    }

    private void indexPdf() {

        if (selectedPdf == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a PDF first.",
                    "No PDF",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        setControlsEnabled(false);

        answerArea.setText(
                "Indexing PDF...\n\n"
                        + "Please wait while the document "
                        + "is processed."
        );

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground()
                    throws Exception {

                Document document =
                        new Document(
                                selectedPdf.getName(),
                                selectedPdf.getAbsolutePath()
                        );

                ragService.indexDocument(
                        document
                );

                return null;
            }

            @Override
            protected void done() {

                try {

                    get();

                    answerArea.setText(
                            "PDF indexed successfully.\n\n"
                                    + selectedPdf.getName()
                    );

                    JOptionPane.showMessageDialog(
                            RAGApplication.this,
                            "PDF indexed successfully.",
                            "Index Complete",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception exception) {

                    Throwable cause =
                            exception.getCause();

                    if (cause == null) {
                        cause = exception;
                    }

                    answerArea.setText(
                            "Unable to index the PDF.\n\n"
                                    + cause.getMessage()
                    );

                    JOptionPane.showMessageDialog(
                            RAGApplication.this,
                            cause.getMessage(),
                            "Indexing Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    setControlsEnabled(true);
                }
            }

        }.execute();
    }

    private void askQuestion() {

        String question =
                questionArea.getText();

        if (question == null
                || question.isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a question.",
                    "Question Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        setControlsEnabled(false);

        answerArea.setText(
                "Searching the documents...\n\n"
                        + "Generating answer..."
        );

        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground()
                    throws Exception {

                return ragService.askQuestion(
                        question.trim(),
                        Config.TOP_K
                );
            }

            @Override
            protected void done() {

                try {

                    String answer =
                            get();

                    answerArea.setText(
                            answer
                    );

                } catch (Exception exception) {

                    Throwable cause =
                            exception.getCause();

                    if (cause == null) {
                        cause = exception;
                    }

                    answerArea.setText(
                            "Unable to answer the question.\n\n"
                                    + cause.getMessage()
                    );

                } finally {

                    setControlsEnabled(true);
                }
            }

        }.execute();
    }

    private void setControlsEnabled(
            boolean enabled) {

        choosePdfButton.setEnabled(
                enabled
        );

        indexPdfButton.setEnabled(
                enabled && selectedPdf != null
        );

        askButton.setEnabled(
                enabled
        );

        questionArea.setEnabled(
                enabled
        );
    }

    public static void launch(
            RAGService ragService) {

        SwingUtilities.invokeLater(() -> {

            RAGApplication application =
                    new RAGApplication(
                            ragService
                    );

            application.setVisible(true);
        });
    }
}