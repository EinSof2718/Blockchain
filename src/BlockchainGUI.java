
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Date;

public class BlockchainGUI extends JFrame {

    private ArrayList<Block> blockchain = new ArrayList<>();
    private ArrayList<JPanel> blockCards = new ArrayList<>();
    private ArrayList<JLabel> chainArrows = new ArrayList<>();

    private JTextField dataField;
    private JSpinner difficultySpinner;
    private JButton mineButton;
    private JButton validateButton;
    private JLabel statusLabel;
    private JPanel chainPanel;
    private JButton saveJsonButton;
    private JButton loadJsonButton;

    // Color Palette for Valid vs. Invalid States
    private final Color VALID_BG = new Color(232, 248, 238);// Soft green
    private final Color VALID_BORDER = new Color(34, 139, 34);// Forest green
    private final Color INVALID_BG = new Color(253, 232, 232);// Soft red
    private final Color INVALID_BORDER = new Color(200, 30, 30);// Crimson red

    public BlockchainGUI() {
        setTitle("Java Blockchain Visualizer");
        setSize(1200, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- TOP PANEL: Controls ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(new JLabel("Block Data:"));

        dataField = new JTextField(16);
        topPanel.add(dataField);

        topPanel.add(new JLabel("Difficulty:"));
        difficultySpinner = new JSpinner(new SpinnerNumberModel(4, 1, 6, 1));
        topPanel.add(difficultySpinner);

        mineButton = new JButton("Mine & Add Block");
        validateButton = new JButton("Validate Chain");
        saveJsonButton = new JButton("Save JSON");
        loadJsonButton = new JButton("Load JSON");

        statusLabel = new JLabel("Status: Ready");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        topPanel.add(mineButton);
        topPanel.add(validateButton);
        topPanel.add(statusLabel);
        topPanel.add(saveJsonButton);
        topPanel.add(loadJsonButton);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER PANEL: Horizontal Block Chain Display ---
        chainPanel = new JPanel();
        chainPanel.setLayout(new BoxLayout(chainPanel, BoxLayout.X_AXIS));
        JScrollPane scrollPane = new JScrollPane(chainPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        add(scrollPane, BorderLayout.CENTER);

        // --- BUTTON ACTIONS ---
        mineButton.addActionListener(e -> addNewBlock());
        validateButton.addActionListener(e -> checkChainValidity());
        saveJsonButton.addActionListener(e->saveBlockchainToJson());
        loadJsonButton.addActionListener(e->loadBlockchainFromJson());

        // Initialize with Genesis Block
        addGenesisBlock();
    }

    private void addGenesisBlock() {
        int currentDiff = (Integer) difficultySpinner.getValue();
        Block genesis = new Block("Genesis Block", "0");
        genesis.mineBlock(currentDiff);
        blockchain.add(genesis);
        updateChainDisplay();
        checkChainValidity();
    }

    private void addNewBlock() {
        String text = dataField.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter some data for the block.");
            return;
        }

        int selectedDifficulty = (Integer) difficultySpinner.getValue();

        mineButton.setEnabled(false);
        difficultySpinner.setEnabled(false);
        statusLabel.setText("Status: Mining (Diff " + selectedDifficulty + ")...");
        statusLabel.setForeground(Color.ORANGE.darker());

        // Run mining in background thread so Swing GUI doesn't freeze
        new SwingWorker<Block, Void>() {
            private long elapsedTimeMs;

            @Override
            protected Block doInBackground()
            {
                long startTime = System.currentTimeMillis();
                String prevHash = blockchain.get(blockchain.size() - 1).hash;
                Block newBlock = new Block(text, prevHash);
                newBlock.mineBlock(selectedDifficulty);
                elapsedTimeMs = System.currentTimeMillis() - startTime;
                return newBlock;
            }

            @Override
            protected void done() {
                try {
                    blockchain.add(get());
                    dataField.setText("");
                    updateChainDisplay();
                    checkChainValidity();
                    if (statusLabel.getText().contains("VALID"))
                        statusLabel.setText(statusLabel.getText() + " (" + elapsedTimeMs + " ms)");

                }
                catch (Exception ex)
                {
                    ex.printStackTrace();
                } finally {
                    mineButton.setEnabled(true);
                    difficultySpinner.setEnabled(true);
                }
            }//done
        }.execute();
    }

    private void updateChainDisplay() {
        chainPanel.removeAll();
        blockCards.clear();
        chainArrows.clear();

        for (int i = 0; i < blockchain.size(); i++)
        {
            Block block = blockchain.get(i);
            JPanel card = createBlockCard(block, i);
            blockCards.add(card);
            chainPanel.add(card);

            // Add visual arrow link between blocks
            if (i < blockchain.size() - 1)
            {
                JLabel arrow = new JLabel(" ---> ");
                arrow.setFont(new Font("Monospaced", Font.BOLD, 18));
                chainArrows.add(arrow);
                chainPanel.add(arrow);
            }//if
        }//for i

        chainPanel.revalidate();
        chainPanel.repaint();
    }

    private JPanel createBlockCard(Block block, int index)
    {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(250, 280));
        card.setMaximumSize(new Dimension(250, 280));
        card.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(VALID_BORDER, 2),
                "Block #" + index,
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));
        card.setBackground(VALID_BG);

        // Build formatted HTML tooltip with full hashes and timestamp
        String fullDetailsTooltip = "<html><body style='font-family: monospace; padding: 4px;'>"
                + "<b>Block #" + index + " Full Details</b><br>"
                + "<b>Timestamp:</b> " + new Date(block.getTimeStamp()) + "<br>"
                + "<b>Prev Hash:</b> " + block.previousHash + "<br>"
                + "<b>Curr Hash:</b> " + block.hash
                + "</body></html>";
        card.setToolTipText(fullDetailsTooltip);

        // Editable Data field to test tampering
        JTextField blockDataField = new JTextField(block.getData());
        blockDataField.setMaximumSize(new Dimension(230, 28));
        blockDataField.addActionListener(e -> {
            block.setData(blockDataField.getText());
            checkChainValidity();
        });

        JButton tamperBtn = new JButton("Save Tampered Data");
        tamperBtn.addActionListener(e -> {
            block.setData(blockDataField.getText());
            checkChainValidity();
        });

        // Hash labels with the same tooltip
        JLabel prevHashLabel = new JLabel("Prev Hash: " + shortenHash(block.previousHash));
        prevHashLabel.setToolTipText(fullDetailsTooltip);

        JLabel currHashLabel = new JLabel("Hash: " + shortenHash(block.hash));
        currHashLabel.setToolTipText(fullDetailsTooltip);

        card.add(new JLabel("Data (Edit & click below to tamper):"));
        card.add(blockDataField);
        card.add(tamperBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(new JLabel("Difficulty: " + block.getDifficulty() + " | Nonce: " + block.getNonce()));
        card.add(Box.createVerticalStrut(10));
        card.add(prevHashLabel);
        card.add(currHashLabel);

        return card;
    }

    private String shortenHash(String hash) {
        if (hash.length() <= 12) return hash;
        return hash.substring(0, 6) + "..." + hash.substring(hash.length() - 6);
    }

    private void checkChainValidity() {
        boolean chainBroken = false;
        int firstBrokenIndex = -1;
        String failureReason = "";

        for (int i = 0; i < blockchain.size(); i++) {
            Block current = blockchain.get(i);
            int blockDiff = current.getDifficulty();
            String hashTarget = new String(new char[blockDiff]).replace('\0', '0');

            // Check if this specific block fails validation
            if (!chainBroken) {
                if (!current.hash.equals(current.calculateHash())) {
                    chainBroken = true;
                    firstBrokenIndex = i;
                    failureReason = "Block #" + i + " data tampered";
                } else if (i > 0 && !blockchain.get(i - 1).hash.equals(current.previousHash)) {
                    chainBroken = true;
                    firstBrokenIndex = i;
                    failureReason = "Broken link at Block #" + i;
                } else if (!current.hash.substring(0, blockDiff).equals(hashTarget)) {
                    chainBroken = true;
                    firstBrokenIndex = i;
                    failureReason = "Block #" + i + " unmined";
                }
            }

            // Apply Green (valid) or Red (tampered / downstream broken) styling
            JPanel card = blockCards.get(i);
            Color bg = chainBroken ? INVALID_BG : VALID_BG;
            Color borderCol = chainBroken ? INVALID_BORDER : VALID_BORDER;
            String titleSuffix = chainBroken ? (i == firstBrokenIndex ? " [TAMPERED]" : " [BROKEN LINK]") : " [VALID]";



            card.setBackground(bg);
            card.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(borderCol, 2),"Block #" + i + titleSuffix,TitledBorder.LEFT,TitledBorder.TOP,null,borderCol));

            if (i > 0)
                chainArrows.get(i - 1).setForeground(chainBroken ? INVALID_BORDER : VALID_BORDER);
        }

        if (chainBroken)
        {
            statusLabel.setText("Status: INVALID! (" + failureReason + ")");
            statusLabel.setForeground(INVALID_BORDER);
        }//if
        else
        {
            statusLabel.setText("Status: VALID CHAIN");
            statusLabel.setForeground(VALID_BORDER);
        }//else
        chainPanel.repaint();
    }


    private void saveBlockchainToJson() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Blockchain as JSON");
        fileChooser.setSelectedFile(new File("blockchain.json"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("JSON Files (*.json)", "json"));

        if(fileChooser.showOpenDialog(this)==JFileChooser.APPROVE_OPTION)
        {
            File file = fileChooser.getSelectedFile();
            if(!file.getName().toLowerCase().endsWith(".json"))
                file = new File(file.getAbsolutePath() + ".json");

            try
            {
                StringBuilder jsonBuilder = new StringBuilder("[\n");
                for(int i=0;i<blockchain.size();i++)
                {
                    jsonBuilder.append(blockchain.get(i).toJson());
                    if(i<blockchain.size()-1)
                        jsonBuilder.append(",");
                    jsonBuilder.append("\n");
                }//for i
                jsonBuilder.append("]");
                Files.write(file.toPath(), jsonBuilder.toString().getBytes(StandardCharsets.UTF_8));
                JOptionPane.showMessageDialog(this, "Blockchain saved successfully to:\n" + file.getAbsolutePath());
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
            }//try-catch
        }//if
    }//saveBlockchainToJson

    private void loadBlockchainFromJson() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Load Blockchain as JSON");
        fileChooser.setFileFilter(new FileNameExtensionFilter("JSON Files (*.json)", "json"));

        if(fileChooser.showOpenDialog(this)==JFileChooser.APPROVE_OPTION)
        {
            File file = fileChooser.getSelectedFile();
            try
            {
                String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).trim();
                if(!content.startsWith("[") || !content.endsWith("]"))
                {
                    throw new IllegalArgumentException("Invalid JSON array format");
                }//if

                String inner = content.substring(1, content.length()-1).trim();
                ArrayList<Block> loadedChain = new ArrayList<>();

                if(!inner.isEmpty())
                {
                    String[] objects = inner.split("\\},\\s*\\{");
                    for(String obj : objects)
                    {
                        String cleanObj = obj.trim();
                        if(!cleanObj.startsWith("{"))
                            cleanObj = "{" + cleanObj;
                        if(!cleanObj.endsWith("}"))
                            cleanObj = cleanObj + "}";

                        loadedChain.add(Block.fromJson(cleanObj));
                    }//for
                }//if
                if(loadedChain.isEmpty())
                    throw new IllegalArgumentException("JSON file contains no blocks");

                blockchain = loadedChain;
                updateChainDisplay();
                checkChainValidity();
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this, "Failed to load JSON: " + ex.getMessage(), "Load Error", JOptionPane.ERROR_MESSAGE);
            }//try-catch
        }//if
    }//loadBlockchainFromJson
}