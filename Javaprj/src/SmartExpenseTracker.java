// ─────────────────────────────────────────────────────────────────────────────
//  IMPORT STATEMENTS
//  These bring in pre-built Java libraries so we can use their classes/methods
//  without writing them from scratch.
// ─────────────────────────────────────────────────────────────────────────────

import java.awt.*;          // Core AWT classes: Color, Font, Graphics, Dimension, etc.
import java.awt.event.*;    // Event handling: ActionListener, MouseAdapter, MouseEvent, etc.
import java.time.LocalDate; // Represents a date (year-month-day) with no time component
import java.time.format.DateTimeFormatter;   // Converts LocalDate to/from formatted Strings
import java.time.format.DateTimeParseException; // Exception thrown when date parsing fails
import java.util.*;         // ArrayList, Map, TreeMap, Collections, etc.
import javax.swing.*;       // All Swing GUI components: JFrame, JPanel, JButton, JTable, etc.
import javax.swing.table.*; // JTable helpers: DefaultTableModel, JTableHeader, DefaultTableCellRenderer


// ═════════════════════════════════════════════════════════════════════════════
//  PROJECT  : Smart Expense Tracker
//  VERSION  : 1.0
//  Layouts used:
//    • BorderLayout  – overall frame structure (NORTH / WEST / CENTER / SOUTH)
//    • GridLayout    – the input form (label | field pairs in a neat grid)
//    • FlowLayout    – button rows and the search bar
//    • BoxLayout     – left sidebar (stacks form card on top of button card)
// ═════════════════════════════════════════════════════════════════════════════


// ─────────────────────────────────────────────────────────────────────────────
//  INTERFACE : Reportable
//  An interface defines a CONTRACT — any class that says "implements Reportable"
//  MUST provide a body for generateReport(). This enforces a consistent API.
// ─────────────────────────────────────────────────────────────────────────────
interface Reportable {
    // Abstract method — no body here. Implementing classes must define it.
    // Returns a single-line text summary of the object (used for reports/logs).
    String generateReport();
}


// ─────────────────────────────────────────────────────────────────────────────
//  CLASS : Expense
//  The core DATA MODEL of the application.
//  Implements Reportable → must define generateReport().
//  Demonstrates ENCAPSULATION: all fields are private; access is via
//  public getters/setters only.
// ─────────────────────────────────────────────────────────────────────────────
class Expense implements Reportable {

    // ── STATIC FIELD ──────────────────────────────────────────────────────────
    // 'static' means this belongs to the CLASS itself, not to any one object.
    // Every time a new Expense is created, idCounter is used then incremented,
    // giving each expense a unique auto-generated ID (1, 2, 3, …).
    private static int idCounter = 1;

    // ── INSTANCE FIELDS (private = encapsulation) ─────────────────────────────
    // These store the data for ONE expense entry.
    // 'private' means no outside class can read or write them directly —
    // they must go through the public getters/setters below.
    private int    expenseId;     // Unique identifier for this expense (auto-assigned)
    private String title;         // Short description, e.g. "Lunch at Canteen"
    private double amount;        // How much was spent, e.g. 250.50
    private String category;      // One of: Food, Travel, Shopping, Bills, Health, …
    private String date;          // Date of expense in "yyyy-MM-dd" format
    private String paymentMethod; // How it was paid: Cash, UPI, Credit Card, etc.
    private String notes;         // Optional extra details entered by the user

    // ── CONSTRUCTOR 1 — For NEW expenses ──────────────────────────────────────
    // Called when adding a brand-new expense. The ID is assigned automatically
    // from idCounter, then idCounter is incremented (idCounter++) for the next one.
    public Expense(String title, double amount, String category,
                   String date, String paymentMethod, String notes) {
        this.expenseId     = idCounter++; // Assign current counter value, then increment it
        this.title         = title;       // Store the title passed in
        this.amount        = amount;      // Store the amount passed in
        this.category      = category;    // Store the category passed in
        this.date          = date;        // Store the date string passed in
        this.paymentMethod = paymentMethod; // Store the payment method passed in
        this.notes         = notes;       // Store the optional notes passed in
    }

    // ── CONSTRUCTOR 2 — Overloaded: For EDITING an existing expense ────────────
    // When we update an expense, we need to keep its original ID.
    // This constructor lets us specify the ID explicitly instead of auto-assigning.
    // Java allows multiple constructors with different parameter lists (overloading).
    public Expense(int id, String title, double amount, String category,
                   String date, String paymentMethod, String notes) {
        this.expenseId     = id;          // Use the given ID (not auto-generated)
        this.title         = title;
        this.amount        = amount;
        this.category      = category;
        this.date          = date;
        this.paymentMethod = paymentMethod;
        this.notes         = notes;
    }

    // ── GETTERS — Public read access to private fields ────────────────────────
    // These are the only way outside classes can READ the field values.
    public int    getExpenseId()     { return expenseId; }      // Returns the unique ID
    public String getTitle()         { return title; }           // Returns the expense title
    public double getAmount()        { return amount; }          // Returns the amount spent
    public String getCategory()      { return category; }        // Returns the category name
    public String getDate()          { return date; }            // Returns date as "yyyy-MM-dd"
    public String getPaymentMethod() { return paymentMethod; }   // Returns how it was paid
    public String getNotes()         { return notes; }           // Returns any extra notes

    // ── SETTERS — Public write access to private fields ───────────────────────
    // These are the only way outside classes can CHANGE the field values.
    // Notice: there is NO setExpenseId() — the ID must never change after creation.
    public void setTitle(String title)                { this.title = title; }
    public void setAmount(double amount)              { this.amount = amount; }
    public void setCategory(String category)          { this.category = category; }
    public void setDate(String date)                  { this.date = date; }
    public void setPaymentMethod(String paymentMethod){ this.paymentMethod = paymentMethod; }
    public void setNotes(String notes)                { this.notes = notes; }

    // ── INTERFACE METHOD IMPLEMENTATION ───────────────────────────────────────
    // @Override tells the compiler: "this method is fulfilling the Reportable contract"
    // String.format() creates a formatted string — %d = integer, %.2f = 2-decimal float, %s = String
    @Override
    public String generateReport() {
        return String.format(
            "ID: %d | %s | ₹%.2f | %s | %s | %s",  // Format template
            expenseId, title, amount, category, date, paymentMethod // Values inserted left to right
        );
    }

    // ── TABLE ROW CONVERTER ───────────────────────────────────────────────────
    // JTable needs data as Object[] arrays (one per row).
    // This method packages all fields of this Expense into one such array.
    // The order matches the column order in the JTable: ID, Title, Amount, …
    public Object[] toTableRow() {
        return new Object[]{
            expenseId,                          // Column 0: ID (int)
            title,                              // Column 1: Title (String)
            String.format("₹%.2f", amount),    // Column 2: Amount formatted as ₹250.00
            category,                           // Column 3: Category (String)
            date,                               // Column 4: Date (String)
            paymentMethod,                      // Column 5: Payment method (String)
            notes                               // Column 6: Notes (String)
        };
    }
}


// ─────────────────────────────────────────────────────────────────────────────
//  CLASS : ExpenseManager
//  The BUSINESS LOGIC LAYER. It knows nothing about the GUI — it just manages
//  the list of Expense objects and provides CRUD operations.
//  CRUD = Create, Read, Update, Delete.
// ─────────────────────────────────────────────────────────────────────────────
class ExpenseManager {

    // ArrayList is a resizable list (unlike a fixed array).
    // It holds all Expense objects in memory during the program's lifetime.
    // Generic type <Expense> means only Expense objects can be stored here.
    private ArrayList<Expense> expenses = new ArrayList<>();

    // ── CREATE ────────────────────────────────────────────────────────────────
    // Adds a new Expense object to the end of the list.
    public void addExpense(Expense e) {
        expenses.add(e); // ArrayList.add() appends the element to the list
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    // Removes the expense whose ID matches the given id.
    // removeIf() iterates the list and removes any element where the lambda returns true.
    // Lambda: "e -> e.getExpenseId() == id" means "remove e if its ID equals the given id"
    // Returns true if something was removed, false if no match was found.
    public boolean deleteExpense(int id) {
        return expenses.removeIf(e -> e.getExpenseId() == id);
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    // Finds the expense with the given id, then replaces ALL its fields with new values.
    // Uses a for-each loop to scan every expense in the list.
    public boolean updateExpense(int id, String title, double amount,
                                 String category, String date,
                                 String paymentMethod, String notes) {
        for (Expense e : expenses) {            // Loop through every expense
            if (e.getExpenseId() == id) {       // Check if this expense's ID matches
                e.setTitle(title);              // Update title via setter
                e.setAmount(amount);            // Update amount via setter
                e.setCategory(category);        // Update category via setter
                e.setDate(date);                // Update date via setter
                e.setPaymentMethod(paymentMethod); // Update payment method via setter
                e.setNotes(notes);              // Update notes via setter
                return true;                    // Signal success — match was found and updated
            }
        }
        return false; // No expense had that ID — update failed
    }

    // ── READ ALL ──────────────────────────────────────────────────────────────
    // Returns a COPY of the list (new ArrayList) so the caller can't accidentally
    // modify the internal list directly. This is a defensive programming technique.
    public ArrayList<Expense> getAllExpenses() {
        return new ArrayList<>(expenses); // Copies all elements into a new ArrayList
    }

    // ── SEARCH BY CATEGORY ───────────────────────────────────────────────────
    // Returns a new list containing only expenses whose category matches.
    // equalsIgnoreCase() compares strings ignoring UPPER/lower case differences.
    public ArrayList<Expense> searchByCategory(String category) {
        ArrayList<Expense> result = new ArrayList<>(); // Empty list to hold matches
        for (Expense e : expenses)                     // Loop through all expenses
            if (e.getCategory().equalsIgnoreCase(category)) // Case-insensitive compare
                result.add(e);                         // Add matching expense to result
        return result;                                 // Return the filtered list
    }

    // ── SEARCH BY DATE ───────────────────────────────────────────────────────
    // Returns expenses matching an exact date string like "2024-06-15".
    // equals() does exact String comparison (case-sensitive, character-by-character).
    public ArrayList<Expense> searchByDate(String date) {
        ArrayList<Expense> result = new ArrayList<>(); // Empty list for results
        for (Expense e : expenses)                     // Loop through all expenses
            if (e.getDate().equals(date))              // Exact date match
                result.add(e);                         // Collect the match
        return result;
    }

    // ── SEARCH BY KEYWORD ────────────────────────────────────────────────────
    // Searches for a keyword inside the title OR notes of each expense.
    // toLowerCase() makes the search case-insensitive by normalising both sides.
    // contains() returns true if the string appears anywhere inside another string.
    public ArrayList<Expense> searchByKeyword(String keyword) {
        ArrayList<Expense> result = new ArrayList<>(); // Empty list for results
        String kw = keyword.toLowerCase();             // Normalise keyword to lowercase once
        for (Expense e : expenses)                     // Loop through all expenses
            if (e.getTitle().toLowerCase().contains(kw) ||   // Check title
                e.getNotes().toLowerCase().contains(kw))     // OR check notes
                result.add(e);                               // Add if either matches
        return result;
    }

    // ── CALCULATE TOTAL ──────────────────────────────────────────────────────
    // Sums up the amount of every expense and returns the grand total.
    public double calculateTotal() {
        double total = 0;                              // Start accumulator at zero
        for (Expense e : expenses) total += e.getAmount(); // Add each amount to total
        return total;                                  // Return the final sum
    }

    // ── MONTHLY SUMMARY ───────────────────────────────────────────────────────
    // Groups expenses by month and totals each month's spending.
    // Returns a Map where keys are "yyyy-MM" strings (e.g. "2024-06")
    // and values are the total amount spent that month.
    // TreeMap keeps keys sorted alphabetically (which = chronologically for "yyyy-MM").
    public Map<String, Double> getMonthlySummary() {
        Map<String, Double> map = new TreeMap<>();     // Sorted map: month → total
        for (Expense e : expenses) {
            String month = e.getDate().substring(0, 7); // Extract "yyyy-MM" from "yyyy-MM-dd"
            // getOrDefault: if month not yet in map, use 0.0 as default; then add this amount
            map.put(month, map.getOrDefault(month, 0.0) + e.getAmount());
        }
        return map; // Return the completed month→total map
    }

    // ── CATEGORY SUMMARY ──────────────────────────────────────────────────────
    // Similar to monthly summary but groups by category name instead of month.
    // Returns Map<categoryName, totalSpent>.
    public Map<String, Double> getCategorySummary() {
        Map<String, Double> map = new TreeMap<>();     // Sorted map: category → total
        for (Expense e : expenses) {
            String cat = e.getCategory();              // Get category name for this expense
            // Add this expense's amount to the running total for its category
            map.put(cat, map.getOrDefault(cat, 0.0) + e.getAmount());
        }
        return map;
    }

    // ── FIND BY ID ────────────────────────────────────────────────────────────
    // Searches for a single Expense with the matching ID.
    // Returns the Expense object if found, or null if not found.
    // Used by the GUI to load an expense's data into the form for editing.
    public Expense findById(int id) {
        for (Expense e : expenses)             // Scan every expense
            if (e.getExpenseId() == id)        // Check if ID matches
                return e;                      // Return immediately on first match
        return null;                           // Return null if no match found
    }
}


// ─────────────────────────────────────────────────────────────────────────────
//  CLASS : SmartExpenseTracker  (Main GUI class — the VIEW layer)
//  Extends JFrame — which means this class IS a window. It inherits all
//  JFrame functionality (minimize, maximize, close, add panels, etc.)
// ─────────────────────────────────────────────────────────────────────────────
public class SmartExpenseTracker extends JFrame {

    // ── COLOUR PALETTE ────────────────────────────────────────────────────────
    // 'static final' = constants. They belong to the class (not objects) and never change.
    // new Color(R, G, B) creates a colour from red, green, blue values (0–255 each).
    private static final Color BG_DARK    = new Color(15,  23,  42);  // Deep navy — main background
    private static final Color BG_PANEL   = new Color(30,  41,  59);  // Slightly lighter — panel background
    private static final Color BG_CARD    = new Color(51,  65,  85);  // Medium slate — card/form background
    private static final Color ACCENT     = new Color(99, 102, 241);  // Indigo purple — primary accent colour
    private static final Color ACCENT2    = new Color(16, 185, 129);  // Emerald green — success/positive colour
    private static final Color ACCENT3    = new Color(245,158,  11);  // Amber orange — warning/highlight colour
    private static final Color TEXT_LIGHT = new Color(248,250,252);   // Near-white — main text colour
    private static final Color TEXT_MUTED = new Color(148,163,184);   // Grey-blue — secondary/label text
    private static final Color ROW_ALT    = new Color(44,  55,  74);  // Slightly lighter navy — alternating table rows

    // ── FONT DEFINITIONS ──────────────────────────────────────────────────────
    // Font(name, style, size). Style: Font.PLAIN, Font.BOLD, Font.ITALIC.
    // These constants let us change a font in one place and it updates everywhere.
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD,  22); // Large bold title
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 13); // Regular label text
    private static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD,  13); // Bold label text
    private static final Font FONT_BTN   = new Font("Segoe UI", Font.BOLD,  12); // Button text
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11); // Small/table text

    // ── DATA ARRAYS ───────────────────────────────────────────────────────────
    // These String arrays populate the JComboBox dropdowns.
    // 'static final' because the list of categories/payment methods never changes at runtime.
    private static final String[] CATEGORIES = {
        "Food", "Travel", "Shopping", "Bills",
        "Health", "Entertainment", "Other"
    };
    private static final String[] PAYMENT_METHODS = {
        "Cash", "Credit Card", "Debit Card",
        "UPI", "Net Banking", "Wallet"
    };

    // ── BUSINESS LOGIC INSTANCE ───────────────────────────────────────────────
    // 'final' means this reference can never be reassigned (but the object itself can change).
    // The GUI delegates all data operations to this manager object.
    private final ExpenseManager manager = new ExpenseManager();

    // ── FORM INPUT COMPONENTS (instance variables) ────────────────────────────
    // These are declared at class level so ALL methods in this class can access them.
    // JTextField = single-line text input box
    private JTextField  tfTitle;      // Input: expense title
    private JTextField  tfAmount;     // Input: expense amount
    private JTextField  tfDate;       // Input: expense date
    private JTextField  tfSearch;     // Input: search keyword
    private JTextField  tfNotes;      // Input: optional notes

    // JComboBox = dropdown selector. <String> means it holds String items.
    private JComboBox<String> cbCategory;   // Dropdown: choose a category
    private JComboBox<String> cbPayment;    // Dropdown: choose payment method
    private JComboBox<String> cbSearchType; // Dropdown: choose what to search by

    // JLabel = non-editable text display
    private JLabel lblSelectedId; // Shows "New Entry" or "Editing ID: X"

    // ── TABLE COMPONENTS ──────────────────────────────────────────────────────
    private JTable            table;       // The visual grid/spreadsheet component
    private DefaultTableModel tableModel;  // Holds the actual data shown in the JTable

    // ── SUMMARY LABEL REFERENCES ──────────────────────────────────────────────
    // These labels are inside the summary cards at the bottom.
    // We hold references so we can update their text whenever data changes.
    private JLabel lblTotal; // Displays total amount spent
    private JLabel lblCount; // Displays number of expense entries
    private JLabel lblAvg;   // Displays average amount per entry

    // ── EDIT-MODE STATE ───────────────────────────────────────────────────────
    // Tracks which expense is currently selected for editing.
    // -1 is our "sentinel value" meaning "nothing selected / adding new".
    private int selectedExpenseId = -1;


    // ═══════════════════════════════════════════════════════════════════════════
    //  CONSTRUCTOR — Called once when the app starts (new SmartExpenseTracker())
    //  Sets up the JFrame window and builds all GUI sections inside it.
    // ═══════════════════════════════════════════════════════════════════════════
    public SmartExpenseTracker() {
        setTitle("Smart Expense Tracker");            // Text shown in the OS window title bar
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Kill the JVM when the window is closed
        setSize(1200, 750);                            // Initial window width × height in pixels
        setMinimumSize(new Dimension(1000, 650));      // Prevent user from shrinking window too small
        setLocationRelativeTo(null);                   // null = centre the window on the screen

        getContentPane().setBackground(BG_DARK);       // Paint the frame's content area dark navy

        setLayout(new BorderLayout(10, 10));           // Main layout: 5 regions, 10px gaps between them

        // Add the four major panels to their respective BorderLayout regions
        add(buildTitlePanel(),   BorderLayout.NORTH);  // Header bar at the top
        add(buildLeftPanel(),    BorderLayout.WEST);   // Form + buttons on the left side
        add(buildCenterPanel(),  BorderLayout.CENTER); // Search bar + table in the middle/right
        add(buildSummaryPanel(), BorderLayout.SOUTH);  // Summary stat cards at the bottom

        loadDemoData();                                // Pre-fill 10 sample expenses for demo
        refreshTable(manager.getAllExpenses());         // Populate JTable with all expenses
        updateSummaryBar();                            // Compute and display total/count/average

        setVisible(true); // Make the window appear on screen (must be called last)
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  PANEL BUILDERS — Each method constructs and returns one section of the UI
    // ═══════════════════════════════════════════════════════════════════════════

    // ── buildTitlePanel ───────────────────────────────────────────────────────
    // Creates the gradient header bar placed at NORTH of the main BorderLayout.
    // Uses an anonymous inner class to override paintComponent for the gradient.
    private JPanel buildTitlePanel() {

        // Anonymous class extending JPanel — we override paintComponent() to draw
        // a gradient background instead of a solid colour (not possible with setBackground).
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);               // Let JPanel do its default painting first
                Graphics2D g2 = (Graphics2D) g;        // Cast to Graphics2D for advanced drawing
                // Enable antialiasing — makes curves and text smoother/less jagged
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // GradientPaint(x1,y1,color1, x2,y2,color2) — linear gradient left→right
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(67, 56, 202),      // Left edge: deep indigo
                    getWidth(), 0, new Color(30, 41, 59) // Right edge: dark slate
                );
                g2.setPaint(gp);                       // Set the gradient as the active paint
                g2.fillRect(0, 0, getWidth(), getHeight()); // Fill the entire panel area
            }
        };

        panel.setPreferredSize(new Dimension(0, 72)); // Height = 72px; 0 width = stretch to fill
        // createEmptyBorder(top, left, bottom, right) adds invisible padding inside the panel
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // ── Left sub-panel: emoji icon + stacked title/subtitle ───────────────
        // FlowLayout(LEFT, hgap, vgap) — items flow left-to-right, aligned left
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false); // transparent — shows the gradient behind it

        JLabel icon = new JLabel("💰");  // Money bag emoji as a visual icon
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30)); // Large emoji font

        // BoxLayout(Y_AXIS) stacks children vertically (top to bottom)
        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false); // Transparent so gradient shows through

        JLabel appName = new JLabel("Smart Expense Tracker"); // Main title text
        appName.setFont(FONT_TITLE);    // Apply our large bold font
        appName.setForeground(TEXT_LIGHT); // White text colour

        JLabel subtitle = new JLabel("Track • Manage • Analyse your Expenses"); // Tagline
        subtitle.setFont(FONT_SMALL);   // Smaller font for subtitle
        subtitle.setForeground(TEXT_MUTED); // Muted grey colour

        titleStack.add(appName);  // Add title as first (top) item in vertical stack
        titleStack.add(subtitle); // Add subtitle below the title

        left.add(icon);       // Icon goes first (leftmost)
        left.add(titleStack); // Then the stacked title/subtitle

        // ── Right: today's date badge ─────────────────────────────────────────
        // LocalDate.now() gets today's date; format() converts it to a readable String
        JLabel dateLbl = new JLabel("Date : " + LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy"))); 
        dateLbl.setFont(FONT_LABEL);    // Regular-sized font
        dateLbl.setForeground(TEXT_MUTED); // Muted grey colour

        panel.add(left,    BorderLayout.WEST); // Left group goes to WEST of this panel's BorderLayout
        panel.add(dateLbl, BorderLayout.EAST); // Date badge goes to EAST (right side)
        return panel; // Return the completed title panel
    }


    // ── buildLeftPanel ─────────────────────────────────────────────────────────
    // Creates the left sidebar containing the input form AND the action buttons.
    // Uses BoxLayout(Y_AXIS) to stack the two cards vertically.
    private JPanel buildLeftPanel() {
        JPanel outer = new JPanel();
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS)); // Stack children top to bottom
        outer.setBackground(BG_PANEL);                           // Dark panel background
        outer.setPreferredSize(new Dimension(340, 0));           // Fixed 340px width; height = auto
        // Padding: 10px top, 10px left, 10px bottom, 6px right
        outer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 6));

        outer.add(buildFormCard());             // Add the input form card at the top
        outer.add(Box.createVerticalStrut(8));  // Add an 8px invisible spacer between cards
        outer.add(buildButtonCard());           // Add the action buttons card below the form

        return outer;
    }


    // ── buildFormCard ──────────────────────────────────────────────────────────
    // Builds the input form using GridLayout — the most important layout choice here.
    // GridLayout(rows, cols, hgap, vgap) creates a rigid grid of equal-size cells.
    // Each label occupies column 0, each input field occupies column 1.
    private JPanel buildFormCard() {
        JPanel card = createCard("Add / Edit Expense"); // Titled card wrapper

        // GridLayout: 8 rows × 2 columns, 6px horizontal gap, 8px vertical gap
        // This automatically aligns all labels and fields into two neat columns
        JPanel grid = new JPanel(new GridLayout(8, 2, 6, 8));
        grid.setBackground(BG_CARD); // Card background colour
        grid.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8)); // Inner padding

        // ── ID/Status indicator label ─────────────────────────────────────────
        lblSelectedId = new JLabel("New Entry"); // Default text when form is empty
        lblSelectedId.setFont(FONT_BOLD);        // Bold font for emphasis
        lblSelectedId.setForeground(ACCENT2);    // Green colour = "ready to add"

        // ── Input fields ──────────────────────────────────────────────────────
        // styledField() creates a consistently styled JTextField
        tfTitle  = styledField("e.g. Lunch at Canteen"); // Title input box
        tfAmount = styledField("e.g. 150.00");            // Amount input box
        tfDate   = styledField(LocalDate.now().toString()); // Date input, pre-filled with today

        // styledCombo() creates a consistently styled JComboBox dropdown
        cbCategory = styledCombo(CATEGORIES);       // Category dropdown
        cbPayment  = styledCombo(PAYMENT_METHODS);  // Payment method dropdown

        tfNotes = styledField("Optional note…"); // Notes input box

        // ── Add label+field pairs to the grid ────────────────────────────────
        // GridLayout fills LEFT-TO-RIGHT, TOP-TO-BOTTOM.
        // So we add: label → field, label → field, etc.
        grid.add(formLabel("ID / Status"));           grid.add(lblSelectedId);
        grid.add(formLabel("Title *"));               grid.add(tfTitle);
        grid.add(formLabel("Amount (₹) *"));          grid.add(tfAmount);
        grid.add(formLabel("Category *"));            grid.add(cbCategory);
        grid.add(formLabel("Date * (yyyy-MM-dd)"));   grid.add(tfDate);
        grid.add(formLabel("Payment *"));             grid.add(cbPayment);
        grid.add(formLabel("Notes"));                 grid.add(tfNotes);
        grid.add(new JLabel());  grid.add(new JLabel()); // Empty row as a bottom spacer

        card.add(grid, BorderLayout.CENTER); // Place the grid inside the card's centre region
        return card;
    }


    // ── buildButtonCard ────────────────────────────────────────────────────────
    // Creates the four action buttons (Add, Update, Delete, Clear).
    // Uses FlowLayout so buttons sit side-by-side and wrap if window is narrow.
    private JPanel buildButtonCard() {
        JPanel card = createCard("Actions"); // Titled card wrapper

        // FlowLayout(CENTER, hgap, vgap) — centres items horizontally with 6px spacing
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        btnPanel.setBackground(BG_CARD); // Match card background

        // Create buttons with distinct accent colours for visual differentiation
        JButton btnAdd    = actionButton("Add",    ACCENT);                   // Indigo = primary action
        JButton btnUpdate = actionButton("Update", new Color(245, 158, 11)); // Amber = edit action
        JButton btnDelete = actionButton("Delete",  new Color(239, 68, 68));  // Red = destructive action
        JButton btnClear  = actionButton("Clear",  new Color(71, 85, 105));   // Steel slate = neutral action

        // Give Clear button a visible border since its background matches the card
        btnClear.setBorder(BorderFactory.createLineBorder(TEXT_MUTED));

        // Wire up button click events to handler methods (lambda = shorter than anonymous class)
        btnAdd.addActionListener(e -> handleAdd());       // Clicking Add calls handleAdd()
        btnUpdate.addActionListener(e -> handleUpdate()); // Clicking Update calls handleUpdate()
        btnDelete.addActionListener(e -> handleDelete()); // Clicking Delete calls handleDelete()
        btnClear.addActionListener(e -> clearForm());     // Clicking Clear resets the form

        // Add buttons to the panel (FlowLayout arranges them left-to-right, centred)
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        card.add(btnPanel, BorderLayout.CENTER); // Place button row inside the card
        return card;
    }


    // ── buildCenterPanel ──────────────────────────────────────────────────────
    // Creates the main content area: search bar on top, expense table below.
    // Uses BorderLayout — NORTH for search, CENTER for the table (stretches to fill).
    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8)); // 0 hgap, 8px vgap between regions
        panel.setBackground(BG_DARK);                       // Dark background
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 10)); // Padding

        panel.add(buildSearchBar(),   BorderLayout.NORTH);  // Search toolbar at top
        panel.add(buildTablePanel(),  BorderLayout.CENTER); // Table fills remaining space

        return panel;
    }


    // ── buildSearchBar ────────────────────────────────────────────────────────
    // Creates a horizontal strip with: label, search-type dropdown, text field, + buttons.
    // FlowLayout(LEFT) makes everything flow left-to-right from the left edge.
    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)); // Left-aligned flow
        bar.setBackground(BG_PANEL); // Panel background
        // CompoundBorder = outer border (line) + inner border (padding)
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BG_CARD, 1, true),    // Thin rounded outline
            BorderFactory.createEmptyBorder(4, 8, 4, 8)          // Inner padding
        ));

        JLabel lbl = new JLabel("Search by:"); // Label explaining the search controls
        lbl.setFont(FONT_BOLD);                     // Bold for emphasis
        lbl.setForeground(TEXT_LIGHT);              // White text

        // Dropdown to select what field to search in
        cbSearchType = styledCombo(new String[]{"Keyword", "Category", "Date"});
        cbSearchType.setPreferredSize(new Dimension(120, 28)); // Fixed size so it doesn't stretch

        // Text box where user types the search query
        tfSearch = styledField("Type and press Search…");
        tfSearch.setPreferredSize(new Dimension(230, 28)); // Wider than the combo

        // Create the four toolbar buttons with their accent colours
        JButton btnSearch  = actionButton("Search",         ACCENT);  // Triggers search
        JButton btnTotal   = actionButton("Show Total",      ACCENT2); // Shows total dialog
        JButton btnMonthly = actionButton("Monthly Report",  ACCENT3); // Shows monthly report
        JButton btnAll     = actionButton("Show All",        BG_CARD); // Resets to full list
        btnAll.setBorder(BorderFactory.createLineBorder(TEXT_MUTED)); // Subtle border for Show All

        // Connect each button to its handler method via lambda
        btnSearch.addActionListener(e -> handleSearch());
        btnTotal.addActionListener(e -> handleShowTotal());
        btnMonthly.addActionListener(e -> handleMonthlyReport());
        btnAll.addActionListener(e -> {
            refreshTable(manager.getAllExpenses()); // Reset table to show ALL expenses
            tfSearch.setText("");                  // Clear the search box
        });

        // Add all components to the FlowLayout panel (left-to-right order)
        bar.add(lbl);
        bar.add(cbSearchType);
        bar.add(tfSearch);
        bar.add(btnSearch);
        bar.add(Box.createHorizontalStrut(14)); // 14px invisible horizontal gap
        bar.add(btnAll);
        bar.add(btnTotal);
        bar.add(btnMonthly);

        return bar;
    }


    // ── buildTablePanel ────────────────────────────────────────────────────────
    // Creates the JTable (spreadsheet-style grid) inside a JScrollPane.
    // The JScrollPane adds scrollbars automatically when there are many rows.
    private JScrollPane buildTablePanel() {

        // Column headers for the table
        String[] cols = {"ID","Title","Amount","Category","Date","Payment","Notes"};

        // DefaultTableModel manages the table's data (rows/columns).
        // We override isCellEditable to return false — user can't edit cells directly.
        tableModel = new DefaultTableModel(cols, 0) { // 0 = start with zero data rows
            @Override
            public boolean isCellEditable(int r, int c) { return false; } // Read-only cells
        };

        table = new JTable(tableModel); // Create JTable using our data model
        styleTable();                   // Apply colours, fonts, row height, etc.

        // ListSelectionListener fires every time the user clicks a different row.
        // getValueIsAdjusting() is false only when the selection has stabilised (not mid-drag).
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1)
                populateFormFromSelection(); // Load selected row's data into the edit form
        });

        JScrollPane sp = new JScrollPane(table);  // Wrap table in scroll pane
        sp.setBackground(BG_DARK);                // Dark background for scroll pane
        sp.getViewport().setBackground(BG_DARK);  // Dark background for the viewport area
        sp.setBorder(BorderFactory.createLineBorder(BG_CARD, 1, true)); // Rounded border
        return sp;
    }


    // ── buildSummaryPanel ──────────────────────────────────────────────────────
    // Creates the footer strip with three "stat card" badges showing live totals.
    // FlowLayout(LEFT) makes the cards sit side-by-side from the left.
    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6)); // 12px gap between cards
        panel.setBackground(BG_DARK);                                       // Dark background
        panel.setBorder(BorderFactory.createEmptyBorder(2, 10, 8, 10));    // Small padding

        // summaryCard() creates a styled card and returns the VALUE label (for updating later)
        // The returned JLabel is stored in lblTotal/Count/Avg so we can setText() later.
        lblTotal = summaryCard("Total Spent", "₹0.00", ACCENT);  // Indigo card
        lblCount = summaryCard("Entries",     "0",      ACCENT2); // Green card
        lblAvg   = summaryCard("Avg / Entry", "₹0.00", ACCENT3); // Amber card

        // getParent() returns the JPanel card that wraps each label — that's what we add to the row
        panel.add(lblTotal.getParent()); // Add the Total card panel
        panel.add(lblCount.getParent()); // Add the Entries card panel
        panel.add(lblAvg.getParent());   // Add the Average card panel

        return panel;
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  BUTTON HANDLERS — Called when buttons are clicked
    // ═══════════════════════════════════════════════════════════════════════════

    // ── handleAdd ─────────────────────────────────────────────────────────────
    // Reads form values, creates a new Expense, adds it to the manager, then refreshes UI.
    private void handleAdd() {
        if (!validateForm()) return; // Stop if any input is invalid (validation shows error)

        // Create a new Expense object using values read from the form components
        Expense e = new Expense(
            tfTitle.getText().trim(),                       // .getText() reads the JTextField value; .trim() removes leading/trailing spaces
            Double.parseDouble(tfAmount.getText().trim()),  // Convert amount String → double
            (String) cbCategory.getSelectedItem(),          // Cast selected combo item to String
            tfDate.getText().trim(),                        // Date string from field
            (String) cbPayment.getSelectedItem(),           // Payment method from dropdown
            tfNotes.getText().trim()                        // Optional notes
        );

        manager.addExpense(e);                         // Delegate to ExpenseManager to store it
        refreshTable(manager.getAllExpenses());          // Reload table with updated full list
        updateSummaryBar();                             // Recalculate and display totals
        clearForm();                                    // Reset form to empty / "New Entry" state
        showToast("Expense added successfully!", ACCENT2); // Show green success message
    }


    // ── handleUpdate ──────────────────────────────────────────────────────────
    // Updates the currently selected expense with new values from the form.
    private void handleUpdate() {
        if (selectedExpenseId == -1) {               // -1 means no row was selected
            showError("Please select a row from the table to update.");
            return; // Exit without doing anything
        }
        if (!validateForm()) return; // Validate form inputs before proceeding

        // Ask ExpenseManager to find the expense by ID and update all its fields
        boolean ok = manager.updateExpense(
            selectedExpenseId,                          // The ID we remembered when row was clicked
            tfTitle.getText().trim(),                   // New title from form
            Double.parseDouble(tfAmount.getText().trim()), // New amount, parsed to double
            (String) cbCategory.getSelectedItem(),      // New category from dropdown
            tfDate.getText().trim(),                    // New date from field
            (String) cbPayment.getSelectedItem(),       // New payment method from dropdown
            tfNotes.getText().trim()                    // New notes from field
        );

        if (ok) {                                      // true = update succeeded
            refreshTable(manager.getAllExpenses());     // Reload table to show updated data
            updateSummaryBar();                        // Recalculate totals
            clearForm();                               // Reset form
            showToast("Expense updated successfully!", ACCENT3); // Amber success message
        } else {
            showError("Could not find the expense to update."); // Should rarely happen
        }
    }


    // ── handleDelete ──────────────────────────────────────────────────────────
    // Deletes the currently selected expense after asking for confirmation.
    private void handleDelete() {
        if (selectedExpenseId == -1) {               // No row selected — nothing to delete
            showError("Please select a row from the table to delete.");
            return;
        }

        // Show a YES/NO confirmation dialog before permanently deleting
        int confirm = JOptionPane.showConfirmDialog(
            this,                                    // Parent window (centres the dialog on this frame)
            "Delete expense ID " + selectedExpenseId + "?", // Message text
            "Confirm Delete",                        // Dialog title bar text
            JOptionPane.YES_NO_OPTION,               // Show Yes and No buttons
            JOptionPane.WARNING_MESSAGE              // Warning icon
        );

        if (confirm == JOptionPane.YES_OPTION) {     // User clicked Yes
            manager.deleteExpense(selectedExpenseId); // Remove from ArrayList
            refreshTable(manager.getAllExpenses());    // Reload table without deleted row
            updateSummaryBar();                       // Recalculate totals
            clearForm();                              // Clear the form
            showToast("🗑 Expense deleted.", new Color(239, 68, 68)); // Red info message
        }
        // If No was clicked, do nothing — dialog closes automatically
    }


    // ── handleSearch ──────────────────────────────────────────────────────────
    // Searches expenses based on the selected search type and keyword.
    // Updates the table to show only matching results.
    private void handleSearch() {
        String keyword = tfSearch.getText().trim();         // Get search text; trim whitespace
        String type    = (String) cbSearchType.getSelectedItem(); // Get selected search type

        if (keyword.isEmpty()) {                           // Don't search with blank input
            showError("Please enter a search term.");
            return;
        }

        ArrayList<Expense> results; // Will hold the matching expenses

        // Switch on the search type to call the correct ExpenseManager method
        switch (type) {
            case "Category":
                results = manager.searchByCategory(keyword); // Search by category name
                break;
            case "Date":
                results = manager.searchByDate(keyword);     // Search by date string
                break;
            default:                                         // "Keyword" (default case)
                results = manager.searchByKeyword(keyword);  // Search title and notes
                break;
        }

        refreshTable(results);                             // Show only matching expenses in table
        lblTotal.setText("Results: " + results.size() + " found"); // Show result count in summary
    }


    // ── handleShowTotal ───────────────────────────────────────────────────────
    // Displays a popup dialog with total entries, total amount, and average.
    private void handleShowTotal() {
        double total = manager.calculateTotal();            // Sum of all expense amounts
        int    count = manager.getAllExpenses().size();      // Number of entries

        // showMessageDialog shows a popup with the given content
        // HTML formatting is supported inside JOptionPane message strings
        JOptionPane.showMessageDialog(
            this,                                          // Parent window
            String.format(
                "<html><h2 style='color:#6366f1'>Total Expense Summary</h2>" +
                "<p>Total Entries : <b>%d</b></p>"        +   // %d = integer placeholder
                "<p>Total Amount  : <b>₹%.2f</b></p>"    +   // %.2f = 2-decimal float
                "<p>Average/Entry : <b>₹%.2f</b></p></html>",
                count, total, count > 0 ? total / count : 0  // Avoid divide-by-zero
            ),
            "Expense Total",                               // Dialog title
            JOptionPane.INFORMATION_MESSAGE                // Information (ℹ) icon
        );
    }


    // ── handleMonthlyReport ───────────────────────────────────────────────────
    // Builds and displays an HTML report showing monthly and category totals.
    private void handleMonthlyReport() {
        Map<String, Double> monthly  = manager.getMonthlySummary();  // Month → total map
        Map<String, Double> category = manager.getCategorySummary(); // Category → total map

        if (monthly.isEmpty()) {                           // No data = nothing to report
            showError("No data available to generate report.");
            return;
        }

        // StringBuilder efficiently builds a long String by appending pieces
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family:Segoe UI;padding:8px'>"); // HTML wrapper

        // ── Monthly table section ─────────────────────────────────────────────
        sb.append("<h2 style='color:#6366f1'>Monthly Report</h2>");
        sb.append("<table border='1' cellpadding='5' cellspacing='0' width='100%'>");
        sb.append("<tr style='background:#6366f1;color:white'><th>Month</th><th>Amount (₹)</th></tr>");

        boolean alt = false; // Toggle for alternating row colours
        for (Map.Entry<String, Double> entry : monthly.entrySet()) { // Iterate sorted month entries
            String bg = alt ? "#f1f5f9" : "#ffffff"; // Alternate between light grey and white
            sb.append(String.format(
                "<tr style='background:%s'><td>%s</td><td>₹%.2f</td></tr>",
                bg, entry.getKey(), entry.getValue() // Month string and its total
            ));
            alt = !alt; // Flip the flag for next row
        }
        sb.append("</table>");

        // ── Category breakdown section ────────────────────────────────────────
        sb.append("<br><h2 style='color:#10b981'>Category Breakdown</h2>");
        sb.append("<table border='1' cellpadding='5' cellspacing='0' width='100%'>");
        sb.append("<tr style='background:#10b981;color:white'><th>Category</th><th>Amount (₹)</th></tr>");

        alt = false; // Reset alternating flag for second table
        for (Map.Entry<String, Double> entry : category.entrySet()) {
            String bg = alt ? "#f1f5f9" : "#ffffff";
            sb.append(String.format(
                "<tr style='background:%s'><td>%s</td><td>₹%.2f</td></tr>",
                bg, entry.getKey(), entry.getValue()
            ));
            alt = !alt;
        }
        sb.append("</table></body></html>");

        // JEditorPane can render HTML — use it to display the report
        JEditorPane editor = new JEditorPane("text/html", sb.toString());
        editor.setEditable(false);                         // Read-only display
        editor.setPreferredSize(new Dimension(420, 400)); // Size of the report area

        // Wrap in JScrollPane in case the report is taller than 400px
        JOptionPane.showMessageDialog(
            this, new JScrollPane(editor),
            "Monthly & Category Report",
            JOptionPane.INFORMATION_MESSAGE
        );
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  FORM HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    // ── populateFormFromSelection ─────────────────────────────────────────────
    // Called when user clicks a table row. Reads that row's expense data
    // and fills the form fields so the user can edit it.
    private void populateFormFromSelection() {
        int row = table.getSelectedRow();   // Get the index of the selected row (-1 if none)
        if (row < 0) return;               // Safety check — exit if nothing is selected

        // Read the ID value from column 0 of the selected row
        // tableModel.getValueAt(row, col) returns an Object; cast to int
        int id = (int) tableModel.getValueAt(row, 0);

        Expense e = manager.findById(id);  // Look up the Expense object with this ID
        if (e == null) return;             // Should not happen, but safety check

        selectedExpenseId = id;            // Remember which expense is being edited
        lblSelectedId.setText("Editing ID: " + id); // Update status label in the form
        lblSelectedId.setForeground(ACCENT3);        // Change label colour to amber (edit mode)

        // Populate each form field with the expense's current values
        tfTitle.setText(e.getTitle());                   // Fill title field
        tfAmount.setText(String.valueOf(e.getAmount())); // Convert double to String for display
        cbCategory.setSelectedItem(e.getCategory());     // Select matching category in dropdown
        tfDate.setText(e.getDate());                     // Fill date field
        cbPayment.setSelectedItem(e.getPaymentMethod()); // Select matching payment method
        tfNotes.setText(e.getNotes());                   // Fill notes field
    }


    // ── clearForm ─────────────────────────────────────────────────────────────
    // Resets all form fields to their default/empty state.
    // Also clears the table selection and resets the edit-mode state.
    private void clearForm() {
        selectedExpenseId = -1;              // Reset to "no selection" sentinel value
        lblSelectedId.setText("New Entry");  // Reset status label text
        lblSelectedId.setForeground(ACCENT2);// Change back to green (add mode)

        tfTitle.setText("");                 // Clear title field
        tfAmount.setText("");                // Clear amount field
        cbCategory.setSelectedIndex(0);      // Reset to first category ("Food")
        tfDate.setText(LocalDate.now().toString()); // Reset date to today
        cbPayment.setSelectedIndex(0);       // Reset to first payment method ("Cash")
        tfNotes.setText("");                 // Clear notes field

        table.clearSelection();              // Deselect any highlighted table row
    }


    // ── validateForm ──────────────────────────────────────────────────────────
    // Checks all mandatory fields for valid input before Add/Update.
    // Returns true if everything is valid, false if any check fails.
    private boolean validateForm() {
        String title  = tfTitle.getText().trim();   // Read and trim title
        String amount = tfAmount.getText().trim();   // Read and trim amount
        String date   = tfDate.getText().trim();     // Read and trim date

        // ── Title checks ──────────────────────────────────────────────────────
        if (title.isEmpty()) {                       // Cannot be blank
            showError("Title cannot be empty.");
            tfTitle.requestFocus();                  // Move cursor to the problem field
            return false;
        }
        if (title.length() > 80) {                  // Reasonable max length
            showError("Title is too long (max 80 chars).");
            return false;
        }

        // ── Amount checks ─────────────────────────────────────────────────────
        if (amount.isEmpty()) {                      // Cannot be blank
            showError("Amount cannot be empty.");
            tfAmount.requestFocus();
            return false;
        }
        try {
            double amt = Double.parseDouble(amount); // Try to convert String → double
            if (amt <= 0) {                          // Amount must be positive
                showError("Amount must be > 0.");
                return false;
            }
        } catch (NumberFormatException ex) {         // parseDouble throws this if text is not a number
            showError("Amount must be a valid number (e.g. 250.50).");
            tfAmount.requestFocus();
            return false;
        }

        // ── Date check ────────────────────────────────────────────────────────
        try {
            // Try to parse the date string — throws DateTimeParseException if format is wrong
            LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (DateTimeParseException ex) {
            showError("Date must be in yyyy-MM-dd format (e.g. 2024-06-15).");
            tfDate.requestFocus();
            return false;
        }

        return true; // All checks passed — input is valid
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  TABLE HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    // ── refreshTable ──────────────────────────────────────────────────────────
    // Clears the JTable and re-populates it from the given expense list.
    // Called after any Add, Update, Delete, or Search operation.
    private void refreshTable(ArrayList<Expense> list) {
        tableModel.setRowCount(0); // Remove all existing rows from the model (clears the table)
        for (Expense e : list)     // Loop through the provided expense list
            tableModel.addRow(e.toTableRow()); // Convert each Expense to Object[] and add as a new row
    }


    // ── styleTable ────────────────────────────────────────────────────────────
    // Applies all visual styling to the JTable and its header.
    // Also sets up the custom alternating-row cell renderer.
    private void styleTable() {
        table.setBackground(BG_DARK);              // Dark background for empty table area
        table.setForeground(TEXT_LIGHT);            // White text colour for cells
        table.setFont(FONT_SMALL);                  // Small font for data rows
        table.setRowHeight(30);                     // Each row is 30px tall (more breathing room)
        table.setGridColor(BG_CARD);                // Colour of the grid lines between cells
        table.setSelectionBackground(ACCENT);       // Indigo highlight for selected row background
        table.setSelectionForeground(Color.WHITE);  // White text on selected row
        table.setShowHorizontalLines(true);         // Show lines between rows
        table.setShowVerticalLines(false);          // Hide vertical column dividers (cleaner look)
        table.setFillsViewportHeight(true);         // Extend table background to fill scroll pane height
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // Distribute columns to fill width

        // ── Header styling ────────────────────────────────────────────────────
        JTableHeader header = table.getTableHeader();    // Get the column-header bar
        header.setBackground(BG_CARD);                   // Slightly lighter background for header
        header.setForeground(ACCENT);                    // Indigo text for column names
        header.setFont(FONT_BOLD);                       // Bold font for column headers
        header.setPreferredSize(new Dimension(0, 36));   // 36px tall header; 0 width = auto
        header.setReorderingAllowed(false);              // Prevent user from dragging columns around

        // ── Alternating row colours — Custom cell renderer ────────────────────
        // DefaultTableCellRenderer is a JLabel that draws each cell.
        // We override getTableCellRendererComponent to change the background per row.
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                // Call super first to get default rendering (text, alignment, etc.)
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);

                if (!sel) { // Only apply custom colours when the row is NOT selected
                    // Even rows (0, 2, 4…) get BG_DARK, odd rows get ROW_ALT (slightly lighter)
                    setBackground(row % 2 == 0 ? BG_DARK : ROW_ALT);
                    setForeground(TEXT_LIGHT); // White text
                }
                // Add left/right padding inside each cell
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this; // Return this (the renderer component) to be drawn
            }
        });

        // ── Column widths ─────────────────────────────────────────────────────
        // setPreferredWidth() suggests a width; JTable still adjusts based on AUTO_RESIZE mode.
        int[] widths = {40, 180, 90, 100, 100, 110, 180}; // Pixel widths for each of 7 columns
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  SUMMARY BAR UPDATER
    // ═══════════════════════════════════════════════════════════════════════════

    // ── updateSummaryBar ──────────────────────────────────────────────────────
    // Recalculates and updates the three stat labels at the bottom of the screen.
    // Call this after any data change (Add, Update, Delete).
    private void updateSummaryBar() {
        ArrayList<Expense> all = manager.getAllExpenses(); // Get current full list
        double total = manager.calculateTotal();           // Sum of all amounts
        int    count = all.size();                         // Number of entries
        double avg   = count > 0 ? total / count : 0;     // Average; guard against divide-by-zero

        lblTotal.setText(String.format("₹%.2f", total));  // Update "Total Spent" label
        lblCount.setText(String.valueOf(count));           // Update "Entries" count label
        lblAvg.setText(String.format("₹%.2f", avg));      // Update "Avg / Entry" label
    }


    // ── summaryCard ───────────────────────────────────────────────────────────
    // Creates one "stat card" panel with a heading and a large value label.
    // BoxLayout(Y_AXIS) stacks the heading above the value vertically.
    // Returns the VALUE JLabel (not the card panel) so the caller can update it later.
    private JLabel summaryCard(String heading, String value, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS)); // Stack heading above value
        card.setBackground(BG_PANEL);                          // Panel background colour
        // CompoundBorder: coloured line on outside, padding on inside
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1, true),   // Coloured 1px rounded border
            BorderFactory.createEmptyBorder(6, 16, 6, 16)      // 6px top/bottom, 16px left/right padding
        ));

        JLabel lHead = new JLabel(heading);              // Heading text (e.g. " Total Spent")
        lHead.setFont(FONT_SMALL);                       // Small font for heading
        lHead.setForeground(accent);                     // Same colour as the border
        lHead.setAlignmentX(Component.CENTER_ALIGNMENT); // Centre-align within BoxLayout

        JLabel lVal = new JLabel(value);                 // Value text (e.g. "₹5,673.00")
        lVal.setFont(new Font("Segoe UI", Font.BOLD, 18)); // Large bold font for the number
        lVal.setForeground(TEXT_LIGHT);                  // White text
        lVal.setAlignmentX(Component.CENTER_ALIGNMENT);  // Centre-align

        card.add(lHead); // Add heading first (top)
        card.add(lVal);  // Add value below it

        return lVal; // Return the value label reference so caller can update its text later
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  UI FACTORY HELPERS — Reusable methods that create styled components
    // ═══════════════════════════════════════════════════════════════════════════

    // ── createCard ────────────────────────────────────────────────────────────
    // Creates a styled panel with a title label at the top (BorderLayout NORTH).
    // Child content is placed in the CENTER. Gives a "card" visual grouping effect.
    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout(4, 4)); // 4px internal gaps
        card.setBackground(BG_CARD);                       // Card background colour
        // CompoundBorder: outer line border + inner padding
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BG_PANEL, 1, true), // Thin rounded line
            BorderFactory.createEmptyBorder(8, 8, 8, 8)         // 8px inner padding all around
        ));

        JLabel lbl = new JLabel(title);               // Card title text
        lbl.setFont(FONT_BOLD);                        // Bold font
        lbl.setForeground(TEXT_MUTED);                 // Muted grey colour (not too prominent)
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0)); // 6px space below the title
        card.add(lbl, BorderLayout.NORTH);             // Pin title to top of card

        return card; // Caller adds their content to BorderLayout.CENTER
    }


    // ── formLabel ─────────────────────────────────────────────────────────────
    // Creates a consistently styled label for the left column of the form grid.
    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);     // Create label with given text
        l.setFont(FONT_LABEL);           // Regular font (not bold — fields are the focus)
        l.setForeground(TEXT_MUTED);     // Muted grey colour
        return l;
    }


    // ── styledField ───────────────────────────────────────────────────────────
    // Creates a styled JTextField (single-line text input) matching the dark theme.
    // The placeholder parameter becomes the tooltip (shown on hover).
    private JTextField styledField(String placeholder) {
        JTextField tf = new JTextField();         // Create empty text field
        tf.setBackground(BG_PANEL);              // Dark input background
        tf.setForeground(TEXT_LIGHT);            // White text colour
        tf.setCaretColor(TEXT_LIGHT);            // White blinking cursor
        tf.setFont(FONT_LABEL);                  // Regular-size font
        // CompoundBorder: subtle border + inner text padding
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BG_CARD, 1, true),  // Thin rounded border
            BorderFactory.createEmptyBorder(4, 8, 4, 8)         // 4px top/bottom, 8px left/right padding
        ));
        tf.setToolTipText(placeholder);          // Tooltip shown when user hovers over the field
        return tf;
    }


    // ── styledCombo ───────────────────────────────────────────────────────────
    // Creates a styled JComboBox (dropdown) matching the dark theme.
    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items); // Create dropdown with given string options
        cb.setBackground(BG_PANEL);                    // Dark background
        cb.setForeground(TEXT_LIGHT);                  // White text
        cb.setFont(FONT_LABEL);                        // Regular font
        cb.setBorder(BorderFactory.createLineBorder(BG_CARD, 1, true)); // Thin rounded border
        return cb;
    }


    // ── actionButton ──────────────────────────────────────────────────────────
    // Creates a styled JButton with a hover effect (colour brightens on mouse-over).
    // 'bg' is the normal background colour; 'hover' is computed as a brighter shade.
    private JButton actionButton(String text, Color bg) {
        JButton btn = new JButton(text);                          // Create button with label text
        btn.setFont(FONT_BTN);                                    // Bold button font
        btn.setBackground(bg);                                    // Set normal background colour
        btn.setForeground(Color.WHITE);                           // White text on all buttons
        btn.setFocusPainted(false);                               // Remove dotted focus rectangle
        btn.setBorderPainted(false);                              // Remove default raised border
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // Show hand cursor on hover
        btn.setPreferredSize(new Dimension(130, 32));              // Fixed 130×32 px button size

        Color hover = bg.brighter(); // Compute a lighter version of bg for the hover state

        // MouseAdapter allows overriding only the methods we need (vs full MouseListener interface)
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); } // Lighten on hover
            @Override
            public void mouseExited (MouseEvent e) { btn.setBackground(bg); }    // Restore on exit
        });

        return btn;
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  DIALOG HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    // ── showError ─────────────────────────────────────────────────────────────
    // Displays an error popup with a red X icon.
    private void showError(String msg) {
        JOptionPane.showMessageDialog(
            this,                           // Parent window (centres dialog here)
            msg,                            // Error message text
            "Validation Error",             // Dialog title bar
            JOptionPane.ERROR_MESSAGE       // Red X icon
        );
    }

    // ── showToast ─────────────────────────────────────────────────────────────
    // Displays a simple info popup. The 'color' parameter is accepted but
    // JOptionPane doesn't support custom colours — kept for potential future use.
    private void showToast(String msg, Color color) {
        JOptionPane.showMessageDialog(
            this,                              // Parent window
            msg,                               // Message text
            "Info",                            // Dialog title
            JOptionPane.INFORMATION_MESSAGE    // Blue info icon
        );
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  DEMO DATA — Pre-loaded sample expenses for demonstration purposes
    //  Remove or comment out this method in a production version.
    // ═══════════════════════════════════════════════════════════════════════════
    private void loadDemoData() {
        // Each line creates an Expense and adds it to the manager
        // Format: new Expense(title, amount, category, date, paymentMethod, notes)
        manager.addExpense(new Expense("Breakfast at Café",   120,  "Food",          "2024-06-01", "UPI",         "Morning oats"));
        manager.addExpense(new Expense("Metro Card Recharge", 500,  "Travel",        "2024-06-02", "Debit Card",  "Monthly pass"));
        manager.addExpense(new Expense("Amazon - Earphones",  999,  "Shopping",      "2024-06-03", "Credit Card", "Noise-cancelling"));
        manager.addExpense(new Expense("Electricity Bill",   1450,  "Bills",         "2024-06-05", "Net Banking", "June bill"));
        manager.addExpense(new Expense("Gym Membership",     1200,  "Health",        "2024-06-07", "Cash",        "3-month plan"));
        manager.addExpense(new Expense("Movie Tickets",       480,  "Entertainment", "2024-06-10", "UPI",         "Weekend show"));
        manager.addExpense(new Expense("Dinner - Zomato",     340,  "Food",          "2024-06-12", "Wallet",      "Late night"));
        manager.addExpense(new Expense("Bus Pass",            200,  "Travel",        "2024-07-01", "Cash",        "July"));
        manager.addExpense(new Expense("Mobile Recharge",     299,  "Bills",         "2024-07-03", "UPI",         "Prepaid"));
        manager.addExpense(new Expense("Notebook & Pen",       85,  "Other",         "2024-07-08", "Cash",        "Stationery"));
    }


    // ═══════════════════════════════════════════════════════════════════════════
    //  MAIN METHOD — Entry point of the entire Java application
    //  The JVM calls this first when the program is run.
    // ═══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {

        // invokeLater() schedules the GUI creation to run on the Event Dispatch Thread (EDT).
        // Swing is NOT thread-safe — all GUI operations must happen on the EDT.
        /*Swing components are not designed to handle simultaneous access from multiple threads, so all GUI creation 
        and updates must happen on the Event Dispatch Thread to avoid rendering corruption and race conditions. */
        // Using a lambda here is equivalent to: new Runnable() { public void run() { ... } }
        SwingUtilities.invokeLater(() -> {
            try {
                // setCrossPlatformLookAndFeel() uses Java's built-in Metal L&F as a base.
                // This gives us more control over colours than the OS-native L&F.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {} // If it fails, default L&F is used — not critical

            new SmartExpenseTracker(); // Create the main window — triggers the constructor
        });
    }
}