package skynet.ui;

import skynet.algorithms.*;
import skynet.ds.*;
import skynet.model.*;
import skynet.util.DataInitialiser;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SkyNet — Global Aviation Logistics & Management System
 * Main Swing GUI covering all 5 DSA phases.
 */
public class SkyNetGUI extends JFrame {

    // ── Shared data structures ────────────────────────────────────────────────
    private final FlightGraph        graph        = new FlightGraph();
    private final PNRHashTable       pnrTable     = new PNRHashTable();
    private final MaxHeapPQ<Passenger> checkInPQ  = new MaxHeapPQ<>();
    private final SkyQueue<String>   boardingQ    = new SkyQueue<>();
    private final SkyStack<String>   cargoStack   = new SkyStack<>();
    private final AVLTree            priceTree    = new AVLTree();
    private       List<Flight>       flightList   = new ArrayList<>();
    private final Airport[]          airports;

    // ── Color scheme (Black + Emerald Green) ───────────────────────────────

    private static final Color BG_DARK   = new Color(10, 10, 10);
    private static final Color BG_PANEL  = new Color(18, 18, 18);
    private static final Color BG_CARD   = new Color(28, 28, 28);

    private static final Color ACCENT    = new Color(16, 185, 129);
    private static final Color ACCENT2   = new Color(52, 211, 153);

    private static final Color TEXT_MAIN = new Color(255, 255, 255);
    private static final Color TEXT_DIM  = new Color(156, 163, 175);

    private static final Color GOLD      = ACCENT;
    private static final Color RED_ALERT = new Color(239, 68, 68);
    public SkyNetGUI() {
        airports = DataInitialiser.createAirports();
        DataInitialiser.populateGraph(graph, airports);
        flightList = DataInitialiser.createFlights(airports);
        DataInitialiser.populatePNR(pnrTable, checkInPQ);
        DataInitialiser.populateCargoStack(cargoStack);
        DataInitialiser.populateBoardingQueue(boardingQ);
        // Populate AVL tree with flight prices
        for (Flight f : flightList) priceTree.insert(f.getCost(), f.getFlightNumber());

        buildUI();
    }

    private void buildUI() {
        setTitle("✈  SkyNet — Global Aviation Logistics & Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);

        // Header
        JPanel header = buildHeader();

        // Tabbed pane for 5 phases
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_PANEL);
        tabs.setForeground(TEXT_MAIN);
        tabs.setFont(new Font("Monospaced", Font.BOLD, 13));

        tabs.addTab("Phase 1 · Navigation",   buildPhase1());
        tabs.addTab("Phase 2 · Check-in",     buildPhase2());
        tabs.addTab("Phase 3 · Search",       buildPhase3());
        tabs.addTab("Phase 4 · Scheduling",   buildPhase4());
        tabs.addTab("Phase 5 · Rerouting",    buildPhase5());

        // Change tab background when selected
        tabs.addChangeListener(e -> tabs.repaint());

        setLayout(new BorderLayout(0, 0));
        add(header, BorderLayout.NORTH);
        add(tabs,   BorderLayout.CENTER);
    }

    // ────────────────────────────────────────────────────────────────────────
    //  HEADER
    // ────────────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_CARD);
        p.setBorder(new MatteBorder(0, 0, 2, 0, ACCENT));

        JLabel title = new JLabel("  ✈  SkyNet  —  Global Aviation Logistics & Management System");
        title.setFont(new Font("Monospaced", Font.BOLD, 18));
        title.setForeground(ACCENT);
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 0));

        JLabel sub = new JLabel("DSA Implementation  |  Graphs · Heaps · Trees · Hashing · Sorting · Backtracking  ");
        sub.setFont(new Font("Monospaced", Font.PLAIN, 12));
        sub.setForeground(TEXT_DIM);

        p.add(title, BorderLayout.WEST);
        p.add(sub,   BorderLayout.EAST);
        return p;
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PHASE 1 — Navigation (Graph + Dijkstra + Kruskal)
    // ────────────────────────────────────────────────────────────────────────
    private JPanel buildPhase1() {
        JPanel root = darkPanel(new BorderLayout(8, 8));
        root.setBorder(pad(12));

        // Controls
        JPanel ctrl = darkPanel(new GridLayout(2, 1, 6, 6));

        // Dijkstra row
        JPanel dijRow = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        dijRow.setBorder(titledBorder("Dijkstra's Shortest Path (O((V+E) log V))"));
        JComboBox<String> fromBox = airportCombo();
        JComboBox<String> toBox   = airportCombo();
        JButton dijBtn  = accentButton("Find Route");
        dijRow.add(label("From:")); dijRow.add(fromBox);
        dijRow.add(label("To:"));   dijRow.add(toBox);
        dijRow.add(dijBtn);
        ctrl.add(dijRow);

        // Kruskal row
        JPanel mstRow = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        mstRow.setBorder(titledBorder("Kruskal's Minimum Spanning Tree (O(E log E))"));
        JButton mstBtn  = accentButton("Build Backup Network");
        JLabel  mstInfo = dimLabel("  Connects all airports at minimum infrastructure cost");
        mstRow.add(mstBtn); mstRow.add(mstInfo);
        ctrl.add(mstRow);

        // Output area
        JTextArea out = outputArea();

        // Graph info table
        String[][] data = new String[airports.length][3];
        for (int i = 0; i < airports.length; i++) {
            Airport a = airports[i];
            data[i][0] = a.getCode();
            data[i][1] = a.getName();
            data[i][2] = a.getCity() + ", " + a.getCountry();
        }
        JTable table = styledTable(data, new String[]{"IATA", "Airport", "Location"});
        JScrollPane tableScroll = darkScroll(table);
        tableScroll.setPreferredSize(new Dimension(0, 180));

        // Events
        dijBtn.addActionListener(e -> {
            String fromCode = (String) fromBox.getSelectedItem();
            String toCode   = (String) toBox.getSelectedItem();
            Airport from    = graph.getAirportByCode(fromCode);
            Airport to      = graph.getAirportByCode(toCode);
            if (from == null || to == null) { out.setText("Invalid airport codes."); return; }
            if (from.equals(to)) { out.setText("Source and destination are the same."); return; }
            String result = Dijkstra.shortestPath(graph, from, to);
            out.setText("─── Dijkstra's Algorithm Result ───\n\n" + result
                    + "\n\nBig-O: O((V + E) log V)  |  V=" + graph.vertexCount()
                    + "  E=" + graph.edgeCount());
        });

        mstBtn.addActionListener(e -> {
            Kruskal.Result r = Kruskal.run(graph);
            out.setText("─── Kruskal's MST — Backup Communication Network ───\n\n"
                    + Kruskal.format(r, graph.vertexCount())
                    + "\n\nBig-O: O(E log E)  |  E=" + graph.edgeCount());
        });

        JPanel south = darkPanel(new BorderLayout(4, 4));
        south.add(darkScroll(out), BorderLayout.CENTER);

        root.add(ctrl,       BorderLayout.NORTH);
        root.add(tableScroll, BorderLayout.CENTER);
        root.add(south,       BorderLayout.SOUTH);
        south.setPreferredSize(new Dimension(0, 220));
        return root;
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PHASE 2 — Check-in (Max-Heap PQ + Queue + Stack)
    // ────────────────────────────────────────────────────────────────────────
    private JPanel buildPhase2() {
        JPanel root = darkPanel(new GridLayout(1, 3, 8, 8));
        root.setBorder(pad(12));

        // ── Check-in Priority Queue (Max-Heap) ───────────────────────────
        JPanel pqPanel = darkPanel(new BorderLayout(4, 4));
        pqPanel.setBorder(titledBorder("Priority Queue (Max-Heap) — Check-in"));

        JTextArea pqOut = outputArea();
        refreshPQDisplay(pqOut);

        JPanel pqBtns = darkPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        JButton pollBtn = accentButton("Serve Next (poll)");
        JButton viewBtn = smallButton("Refresh");

        // Add passenger controls
        JPanel addRow = darkPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        JTextField pnrField  = darkField("PNR011");
        JTextField nameField = darkField("New Passenger");
        JComboBox<String> classBox = new JComboBox<>(new String[]{"ECONOMY","GOLD","PLATINUM"});
        styleCombo(classBox);
        JButton addBtn = smallButton("Add to Queue");
        addRow.add(dimLabel("PNR:")); addRow.add(pnrField);
        addRow.add(dimLabel("Name:")); addRow.add(nameField);
        addRow.add(dimLabel("Class:")); addRow.add(classBox);
        addRow.add(addBtn);

        pqBtns.add(pollBtn); pqBtns.add(viewBtn);

        addBtn.addActionListener(e -> {
            try {
                String pnr  = pnrField.getText().trim();
                String name = nameField.getText().trim();
                Passenger.TicketClass tc = Passenger.TicketClass.valueOf(
                        (String) classBox.getSelectedItem());
                if (pnr.isEmpty() || name.isEmpty()) { pqOut.setText("Fill in PNR and Name."); return; }
                Passenger p = new Passenger(pnr, name, "X0000000", tc, "FL000", 1);
                checkInPQ.offer(p);
                pnrTable.put(pnr, p);
                refreshPQDisplay(pqOut);
            } catch (Exception ex) { pqOut.setText("Error: " + ex.getMessage()); }
        });

        pollBtn.addActionListener(e -> {
            if (checkInPQ.isEmpty()) { pqOut.setText("Check-in queue is empty."); return; }
            Passenger served = checkInPQ.poll();
            pqOut.setText("✔ Served: " + served + "\n\n");
            refreshPQDisplay(pqOut, true);
        });

        viewBtn.addActionListener(e -> refreshPQDisplay(pqOut));

        pqPanel.add(addRow,           BorderLayout.NORTH);
        pqPanel.add(darkScroll(pqOut), BorderLayout.CENTER);
        pqPanel.add(pqBtns,           BorderLayout.SOUTH);

        // ── Boarding Queue (FIFO) ────────────────────────────────────────
        JPanel qPanel = darkPanel(new BorderLayout(4, 4));
        qPanel.setBorder(titledBorder("Boarding Gate — FIFO Queue"));
        JTextArea qOut = outputArea();
        refreshQueueDisplay(qOut);

        JPanel qBtns = darkPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        JTextField boardName = darkField("Passenger name");
        JButton enqBtn   = smallButton("Board (enqueue)");
        JButton deqBtn   = accentButton("Gate → (dequeue)");
        qBtns.add(boardName); qBtns.add(enqBtn); qBtns.add(deqBtn);

        enqBtn.addActionListener(e -> {
            String n = boardName.getText().trim();
            if (n.isEmpty()) return;
            boardingQ.enqueue(n);
            boardName.setText("");
            refreshQueueDisplay(qOut);
        });
        deqBtn.addActionListener(e -> {
            if (boardingQ.isEmpty()) { qOut.setText("Boarding queue is empty."); return; }
            String boarded = boardingQ.dequeue();
            qOut.setText("✈ Boarded: " + boarded + "\n\n");
            refreshQueueDisplay(qOut, true);
        });

        qPanel.add(darkScroll(qOut), BorderLayout.CENTER);
        qPanel.add(qBtns,           BorderLayout.SOUTH);

        // ── Cargo Stack (LIFO) ────────────────────────────────────────────
        JPanel sPanel = darkPanel(new BorderLayout(4, 4));
        sPanel.setBorder(titledBorder("Cargo Hold — LIFO Stack"));
        JTextArea sOut = outputArea();
        refreshStackDisplay(sOut);

        JPanel sBtns = darkPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        JTextField cargoItem = darkField("Item");
        JButton pushBtn  = smallButton("Load (push)");
        JButton popBtn   = accentButton("Unload (pop)");
        sBtns.add(cargoItem); sBtns.add(pushBtn); sBtns.add(popBtn);

        pushBtn.addActionListener(e -> {
            String item = cargoItem.getText().trim();
            if (item.isEmpty()) return;
            cargoStack.push(item);
            cargoItem.setText("");
            refreshStackDisplay(sOut);
        });
        popBtn.addActionListener(e -> {
            if (cargoStack.isEmpty()) { sOut.setText("Cargo hold is empty."); return; }
            String removed = cargoStack.pop();
            sOut.setText("📦 Unloaded: " + removed + "\n\n");
            refreshStackDisplay(sOut, true);
        });

        sPanel.add(darkScroll(sOut), BorderLayout.CENTER);
        sPanel.add(sBtns,           BorderLayout.SOUTH);

        root.add(pqPanel);
        root.add(qPanel);
        root.add(sPanel);
        return root;
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PHASE 3 — Search (AVL Tree + Hash Table)
    // ────────────────────────────────────────────────────────────────────────
    private JPanel buildPhase3() {
        JPanel root = darkPanel(new GridLayout(1, 2, 8, 8));
        root.setBorder(pad(12));

        // ── AVL Tree ─────────────────────────────────────────────────────
        JPanel avlPanel = darkPanel(new BorderLayout(4, 4));
        avlPanel.setBorder(titledBorder("AVL Tree — Flight Price Range Query (O(log n))"));
        JTextArea avlOut = outputArea();

        // Show all prices on load
        avlOut.setText("All flight prices (in-order BST traversal):\n\n"
                + String.join("\n", priceTree.inOrder())
                + "\n\nAVL Tree height: " + priceTree.getHeight()
                + "\nBig-O: insert O(log n) · search O(log n) · range O(log n + k)");

        JPanel avlCtrl = darkPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JTextField minField = darkField("300");
        JTextField maxField = darkField("700");
        JButton rangeBtn = accentButton("Range Query");
        JButton allBtn   = smallButton("Show All");
        avlCtrl.add(dimLabel("Min $")); avlCtrl.add(minField);
        avlCtrl.add(dimLabel("Max $")); avlCtrl.add(maxField);
        avlCtrl.add(rangeBtn); avlCtrl.add(allBtn);

        // Add new price
        JPanel addPrice = darkPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JTextField priceField  = darkField("450");
        JTextField flightField = darkField("XX999");
        JButton insertBtn = smallButton("Insert Price");
        addPrice.add(dimLabel("Price $")); addPrice.add(priceField);
        addPrice.add(dimLabel("Flight:")); addPrice.add(flightField);
        addPrice.add(insertBtn);

        rangeBtn.addActionListener(e -> {
            try {
                double min = Double.parseDouble(minField.getText().trim());
                double max = Double.parseDouble(maxField.getText().trim());
                List<String> results = priceTree.rangeQuery(min, max);
                avlOut.setText(String.format("Range query [$%.0f – $%.0f]:\n\n", min, max)
                        + (results.isEmpty() ? "No flights found in this range."
                                             : String.join("\n", results))
                        + "\n\nResults: " + results.size()
                        + "\nAVL height: " + priceTree.getHeight()
                        + "\nBig-O: O(log n + k)");
            } catch (NumberFormatException ex) {
                avlOut.setText("Please enter valid numbers for min/max price.");
            }
        });

        allBtn.addActionListener(e -> {
            avlOut.setText("All prices (sorted, in-order):\n\n"
                    + String.join("\n", priceTree.inOrder())
                    + "\n\nAVL Tree height: " + priceTree.getHeight());
        });

        insertBtn.addActionListener(e -> {
            try {
                double price  = Double.parseDouble(priceField.getText().trim());
                String flight = flightField.getText().trim();
                priceTree.insert(price, flight);
                avlOut.setText("Inserted $" + (int) price + " → " + flight
                        + "\n\nUpdated tree (in-order):\n\n"
                        + String.join("\n", priceTree.inOrder())
                        + "\n\nNew AVL height: " + priceTree.getHeight());
            } catch (NumberFormatException ex) {
                avlOut.setText("Invalid price.");
            }
        });

        JPanel avlTop = darkPanel(new BorderLayout(4,4));
        avlTop.add(avlCtrl,  BorderLayout.NORTH);
        avlTop.add(addPrice, BorderLayout.SOUTH);

        avlPanel.add(avlTop,           BorderLayout.NORTH);
        avlPanel.add(darkScroll(avlOut), BorderLayout.CENTER);

        // ── Hash Table ────────────────────────────────────────────────────
        JPanel htPanel = darkPanel(new BorderLayout(4, 4));
        htPanel.setBorder(titledBorder("Hash Table — PNR Passenger Lookup (O(1))"));
        JTextArea htOut = outputArea();

        htOut.setText(pnrTable.toString() + "\n\nAll registered passengers:\n\n"
                + pnrTable.values().stream().map(Passenger::toString)
                            .collect(Collectors.joining("\n")));

        JPanel htCtrl = darkPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JTextField pnrSearch = darkField("PNR001");
        JButton lookupBtn  = accentButton("Lookup Passenger");
        JButton allPaxBtn  = smallButton("List All");
        JButton removeBtn  = smallButton("Remove");
        htCtrl.add(dimLabel("PNR:")); htCtrl.add(pnrSearch);
        htCtrl.add(lookupBtn); htCtrl.add(allPaxBtn); htCtrl.add(removeBtn);

        lookupBtn.addActionListener(e -> {
            String pnr = pnrSearch.getText().trim().toUpperCase();
            Passenger p = pnrTable.get(pnr);
            if (p == null) {
                htOut.setText("⚠ No passenger found for PNR: " + pnr
                        + "\n\nBig-O: O(1) average | O(n) worst (collision chain)");
            } else {
                htOut.setText("✔ Passenger Found:\n\n" + p
                        + "\n\nHash bucket: " + Math.abs(pnr.hashCode() % 16)
                        + "\nLoad factor: " + String.format("%.2f", pnrTable.loadFactor())
                        + "\nBig-O: O(1) average");
            }
        });

        allPaxBtn.addActionListener(e -> {
            htOut.setText(pnrTable.toString() + "\n\nAll passengers:\n\n"
                    + pnrTable.values().stream().map(Passenger::toString)
                                .collect(Collectors.joining("\n")));
        });

        removeBtn.addActionListener(e -> {
            String pnr = pnrSearch.getText().trim().toUpperCase();
            boolean removed = pnrTable.remove(pnr);
            htOut.setText(removed ? "✔ Removed PNR: " + pnr
                                   : "⚠ PNR not found: " + pnr);
        });

        htPanel.add(htCtrl,           BorderLayout.NORTH);
        htPanel.add(darkScroll(htOut), BorderLayout.CENTER);

        root.add(avlPanel);
        root.add(htPanel);
        return root;
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PHASE 4 — Scheduling (QuickSort + MergeSort + KMP)
    // ────────────────────────────────────────────────────────────────────────
    private JPanel buildPhase4() {
        JPanel root = darkPanel(new BorderLayout(8, 8));
        root.setBorder(pad(12));

        // Sorting controls
        JPanel sortCtrl = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        sortCtrl.setBorder(titledBorder("Sorting Algorithms — Flight Schedules"));

        JComboBox<String> sortBy = new JComboBox<>(
                new String[]{"Departure Time","Cost","Duration","Fuel Efficiency"});
        styleCombo(sortBy);
        JButton quickBtn = accentButton("QuickSort");
        JButton mergeBtn = accentButton("MergeSort");
        JLabel timeLabel = dimLabel("");
        sortCtrl.add(label("Sort by:")); sortCtrl.add(sortBy);
        sortCtrl.add(quickBtn); sortCtrl.add(mergeBtn);
        sortCtrl.add(timeLabel);

        // KMP search
        JPanel kmpCtrl = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        kmpCtrl.setBorder(titledBorder("KMP String Matching — Passenger Manifest"));
        JTextField kmpField = darkField("Alice");
        JButton    kmpBtn   = accentButton("Search Names");
        kmpCtrl.add(dimLabel("Pattern:")); kmpCtrl.add(kmpField); kmpCtrl.add(kmpBtn);

        // Results table
        String[] cols = {"Flight","From","To","Departs","Cost $","Duration","Fuel Eff."};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(model);
        populateFlightTable(model, flightList);

        JTextArea kmpOut = outputArea();
        kmpOut.setPreferredSize(new Dimension(0, 100));

        quickBtn.addActionListener(e -> {
            List<Flight> copy = new ArrayList<>(flightList);
            long start = System.nanoTime();
            SortingAlgorithms.quickSort(copy, getComp(sortBy));
            long elapsed = System.nanoTime() - start;
            populateFlightTable(model, copy);
            timeLabel.setText(String.format("  QuickSort: %.3f ms  |  O(n log n) avg", elapsed / 1e6));
        });

        mergeBtn.addActionListener(e -> {
            long start = System.nanoTime();
            List<Flight> sorted = SortingAlgorithms.mergeSort(flightList, getComp(sortBy));
            long elapsed = System.nanoTime() - start;
            populateFlightTable(model, sorted);
            timeLabel.setText(String.format("  MergeSort: %.3f ms  |  O(n log n) stable", elapsed / 1e6));
        });

        kmpBtn.addActionListener(e -> {
            String pattern = kmpField.getText().trim();
            if (pattern.isEmpty()) { kmpOut.setText("Enter a search pattern."); return; }
            List<String> names = pnrTable.values().stream()
                    .map(Passenger::getName).collect(Collectors.toList());
            long start   = System.nanoTime();
            List<String> matches = KMP.searchManifest(names, pattern);
            long elapsed = System.nanoTime() - start;

            // Show match positions for first result
            StringBuilder sb = new StringBuilder();
            sb.append("KMP search for \"").append(pattern).append("\" in manifest:\n\n");
            if (matches.isEmpty()) {
                sb.append("No matches found.");
            } else {
                matches.forEach(m -> sb.append("  ✔ ").append(m).append("\n"));
                sb.append("\nMatches: ").append(matches.size());
                // Show LPS table for pattern
                int[] lps = KMP.buildLPS(pattern.toLowerCase());
                sb.append("\nLPS (failure) table: ").append(Arrays.toString(lps));
            }
            sb.append(String.format("\n\nTime: %.4f ms  |  Big-O: O(n + m)", elapsed / 1e6));
            kmpOut.setText(sb.toString());
        });

        JPanel top = darkPanel(new GridLayout(2, 1, 4, 4));
        top.add(sortCtrl); top.add(kmpCtrl);

        root.add(top,                            BorderLayout.NORTH);
        root.add(darkScroll(table),              BorderLayout.CENTER);
        root.add(darkScroll(kmpOut),             BorderLayout.SOUTH);
        kmpOut.setRows(5);

        return root;
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PHASE 5 — Rerouting (Backtracking)
    // ────────────────────────────────────────────────────────────────────────
    private JPanel buildPhase5() {
        JPanel root = darkPanel(new BorderLayout(8, 8));
        root.setBorder(pad(12));

        JPanel ctrl = darkPanel(new GridLayout(2, 1, 6, 6));
        ctrl.setBorder(titledBorder("Recursive Backtracking — Contingency Rerouting"));

        JPanel row1 = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JComboBox<String> srcBox   = airportCombo();
        JComboBox<String> dstBox   = airportCombo();
        JButton rerouteBtn = accentButton("Find All Alternative Paths");
        JTextField maxPathsField = darkField("10");
        row1.add(label("From:"));     row1.add(srcBox);
        row1.add(label("To:"));       row1.add(dstBox);
        row1.add(label("Max paths:")); row1.add(maxPathsField);
        row1.add(rerouteBtn);

        JPanel row2 = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row2.add(dimLabel("Block airports (comma-separated IATA codes, e.g. DXB,SIN):"));
        JTextField blockField = darkField("DXB");
        row2.add(blockField);

        ctrl.add(row1); ctrl.add(row2);

        JTextArea out = outputArea();
        out.setText("Enter source, destination, and any blocked airports, then click Find.\n\n"
                + "Backtracking explores all paths by:\n"
                + "  1. Marking current airport as visited\n"
                + "  2. Recursively exploring each unvisited neighbour\n"
                + "  3. Backtracking when dead-end or destination reached\n"
                + "  4. Skipping blocked airports entirely\n\n"
                + "Big-O: O(V!) worst case  |  O(V + E) with pruning\n"
                + "Space: O(V) recursion stack");

        rerouteBtn.addActionListener(e -> {
            String srcCode = (String) srcBox.getSelectedItem();
            String dstCode = (String) dstBox.getSelectedItem();
            Airport src = graph.getAirportByCode(srcCode);
            Airport dst = graph.getAirportByCode(dstCode);
            if (src == null || dst == null) { out.setText("Invalid airports."); return; }
            if (src.equals(dst)) { out.setText("Source and destination must differ."); return; }

            // Parse blocked airports
            Set<Airport> blocked = new HashSet<>();
            String blockStr = blockField.getText().trim();
            if (!blockStr.isEmpty()) {
                for (String code : blockStr.split(",")) {
                    Airport b = graph.getAirportByCode(code.trim().toUpperCase());
                    if (b != null && !b.equals(src) && !b.equals(dst)) blocked.add(b);
                }
            }

            int maxPaths;
            try { maxPaths = Integer.parseInt(maxPathsField.getText().trim()); }
            catch (NumberFormatException ex) { maxPaths = 10; }

            long start = System.nanoTime();
            BacktrackingRerouter.RerouteResult r =
                    BacktrackingRerouter.findAlternativePaths(graph, src, dst, blocked, maxPaths);
            long elapsed = System.nanoTime() - start;

            String result = BacktrackingRerouter.format(r, src, dst);
            out.setText(result + "\n\n"
                    + "Blocked: " + (blocked.isEmpty() ? "none"
                            : blocked.stream().map(Airport::getCode).collect(Collectors.joining(", ")))
                    + String.format("\nTime: %.3f ms", elapsed / 1e6)
                    + "\nBig-O: O(V!) worst  |  practical with pruning");
        });

        root.add(ctrl,           BorderLayout.NORTH);
        root.add(darkScroll(out), BorderLayout.CENTER);
        return root;
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Helper: refresh displays
    // ────────────────────────────────────────────────────────────────────────
    private void refreshPQDisplay(JTextArea out) { refreshPQDisplay(out, false); }
    private void refreshPQDisplay(JTextArea out, boolean append) {
        List<Passenger> sorted = checkInPQ.toSortedList();
        StringBuilder sb = new StringBuilder(append ? out.getText() : "");
        sb.append("─── Priority Queue (Max-Heap) — size: ").append(checkInPQ.size()).append(" ───\n\n");
        if (sorted.isEmpty()) sb.append("Queue is empty.\n");
        else for (int i = 0; i < sorted.size(); i++)
            sb.append(String.format("  %2d. %s%n", i + 1, sorted.get(i)));
        sb.append("\nBig-O: poll/offer O(log n)  |  peek O(1)");
        out.setText(sb.toString());
    }

    private void refreshQueueDisplay(JTextArea out) { refreshQueueDisplay(out, false); }
    private void refreshQueueDisplay(JTextArea out, boolean append) {
        List<String> items = boardingQ.toList();
        StringBuilder sb = new StringBuilder(append ? out.getText() : "");
        sb.append("─── Boarding Queue (FIFO) — size: ").append(boardingQ.size()).append(" ───\n\n");
        if (items.isEmpty()) sb.append("Queue is empty.\n");
        else { sb.append("Front → Rear:\n"); for (String s : items) sb.append("  ").append(s).append("\n"); }
        sb.append("\nBig-O: enqueue/dequeue O(1)");
        out.setText(sb.toString());
    }

    private void refreshStackDisplay(JTextArea out) { refreshStackDisplay(out, false); }
    private void refreshStackDisplay(JTextArea out, boolean append) {
        List<String> items = cargoStack.toList();
        StringBuilder sb = new StringBuilder(append ? out.getText() : "");
        sb.append("─── Cargo Stack (LIFO) — size: ").append(cargoStack.size()).append(" ───\n\n");
        if (items.isEmpty()) sb.append("Stack is empty.\n");
        else {
            sb.append("Top ↓\n");
            for (int i = items.size() - 1; i >= 0; i--)
                sb.append("  ").append(items.get(i)).append("\n");
        }
        sb.append("\nBig-O: push/pop/peek O(1)");
        out.setText(sb.toString());
    }

    private void populateFlightTable(DefaultTableModel model, List<Flight> flights) {
        model.setRowCount(0);
        for (Flight f : flights) {
            model.addRow(new Object[]{
                f.getFlightNumber(),
                f.getOrigin().getCode(),
                f.getDestination().getCode(),
                f.getDepartureTime(),
                String.format("$%.0f", f.getCost()),
                f.getDurationMinutes() + " min",
                String.format("%.1f km/L", f.getFuelEfficiency())
            });
        }
    }

    private Comparator<Flight> getComp(JComboBox<String> box) {
        String sel = (String) box.getSelectedItem();
        if (sel == null) return SortingAlgorithms.BY_DEPARTURE;
        return switch (sel) {
            case "Cost"           -> SortingAlgorithms.BY_COST;
            case "Duration"       -> SortingAlgorithms.BY_DURATION;
            case "Fuel Efficiency"-> SortingAlgorithms.BY_FUEL_EFFICIENCY;
            default               -> SortingAlgorithms.BY_DEPARTURE;
        };
    }

    // ────────────────────────────────────────────────────────────────────────
    //  UI Helpers
    // ────────────────────────────────────────────────────────────────────────
    private JPanel darkPanel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(BG_PANEL);
        return p;
    }

    private JTextArea outputArea() {
        JTextArea ta = new JTextArea();
        ta.setBackground(new Color(14, 14, 14));
        ta.setForeground(TEXT_MAIN);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ta.setEditable(false);
        ta.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        ta.setCaretColor(ACCENT);
        return ta;
    }

    private JScrollPane darkScroll(Component c) {
        JScrollPane sp = new JScrollPane(c);

        sp.setBackground(BG_DARK);
        sp.getViewport().setBackground(BG_DARK);

        sp.setBorder(
                BorderFactory.createLineBorder(
                        new Color(35, 35, 35), 1
                )
        );

        sp.getVerticalScrollBar().setBackground(BG_CARD);

        return sp;
    }

    private JButton accentButton(String text) {
        JButton b = new JButton(text);

        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);

        b.setFont(new Font("Monospaced", Font.BOLD, 12));

        b.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 18, 8, 18
                )
        );

        b.setFocusPainted(false);
        b.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(ACCENT2);
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(ACCENT);
            }
        });

        return b;
    }

    private JButton smallButton(String text) {
        JButton b = new JButton(text);

        b.setBackground(BG_CARD);
        b.setForeground(TEXT_MAIN);

        b.setFont(
                new Font(
                        "Monospaced",
                        Font.PLAIN,
                        11
                )
        );

        b.setBorder(
                BorderFactory.createLineBorder(
                        ACCENT,
                        1
                )
        );

        b.setFocusPainted(false);

        b.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        return b;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_MAIN);
        l.setFont(new Font("Monospaced", Font.BOLD, 12));
        return l;
    }

    private JLabel dimLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_DIM);
        l.setFont(new Font("Monospaced", Font.PLAIN, 11));
        return l;
    }

    private JTextField darkField(String placeholder) {
        JTextField f = new JTextField(placeholder, 8);
        f.setBackground(BG_CARD);
        f.setForeground(TEXT_MAIN);
        f.setCaretColor(ACCENT);
        f.setFont(new Font("Monospaced", Font.PLAIN, 12));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(40, 80, 150)),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)));
        return f;
    }

    private JComboBox<String> airportCombo() {
        String[] codes = Arrays.stream(airports).map(Airport::getCode).toArray(String[]::new);
        JComboBox<String> cb = new JComboBox<>(codes);
        styleCombo(cb);
        return cb;
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setBackground(BG_CARD);
        cb.setForeground(TEXT_MAIN);
        cb.setFont(new Font("Monospaced", Font.PLAIN, 12));
    }

    private TitledBorder titledBorder(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(30, 80, 160)), title);
        tb.setTitleColor(GOLD);
        tb.setTitleFont(new Font("Monospaced", Font.BOLD, 11));
        return tb;
    }

    private EmptyBorder pad(int px) {
        return new EmptyBorder(px, px, px, px);
    }

    private JTable styledTable(String[][] data, String[] cols) {
        JTable t = new JTable(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        styleTable(t);
        return t;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        styleTable(t);
        return t;
    }

    private void styleTable(JTable t) {

        t.setBackground(new Color(12, 12, 12));
        t.setForeground(TEXT_MAIN);

        t.setGridColor(new Color(40, 40, 40));

        t.setFont(new Font("Monospaced", Font.PLAIN, 12));
        t.setRowHeight(26);

        t.setSelectionBackground(ACCENT);
        t.setSelectionForeground(Color.BLACK);

        JTableHeader h = t.getTableHeader();

        h.setBackground(BG_CARD);
        h.setForeground(ACCENT);

        h.setFont(new Font("Monospaced", Font.BOLD, 12));
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Entry point
    // ────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception ignored) {}

        UIManager.put(
                "TabbedPane.selected",
                new Color(16, 185, 129)
        );

        UIManager.put(
                "TabbedPane.background",
                new Color(18, 18, 18)
        );

        UIManager.put(
                "TabbedPane.foreground",
                Color.WHITE
        );

        UIManager.put(
                "TabbedPane.contentBorderInsets",
                new Insets(2, 2, 2, 2)
        );

        SwingUtilities.invokeLater(
                () -> new SkyNetGUI().setVisible(true)
        );
    }
}
