import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class Task1_OnlineReservationSystem {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ORSLoginFrame().setVisible(true));
    }
}

class ORSUtil {
    static final File DATA_DIR = new File("data");
    static final File USERS = new File(DATA_DIR, "users.csv");
    static final File RES = new File(DATA_DIR, "reservations.csv");

    static void ensure() {
        if (!DATA_DIR.exists()) DATA_DIR.mkdirs();
        try {
            if (!USERS.exists()) {
                Files.write(USERS.toPath(), Arrays.asList("user1,pass1", "admin,admin"));
            }
            if (!RES.exists()) Files.createFile(RES.toPath());
        } catch (IOException e) { e.printStackTrace(); }
    }

    static boolean checkLogin(String id, String pass) {
        ensure();
        try (BufferedReader br = new BufferedReader(new FileReader(USERS))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length >= 2 && p[0].equals(id) && p[1].equals(pass)) return true;
            }
        } catch (IOException ignored) {}
        return false;
    }

    static String genPNR() { return "PNR" + System.currentTimeMillis(); }
}

class ORSLoginFrame extends JFrame {
    JTextField user = new JTextField(15);
    JPasswordField pass = new JPasswordField(15);

    ORSLoginFrame() {
        super("Online Reservation – Login");
        ORSUtil.ensure();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(360, 200); setLocationRelativeTo(null);
        JPanel p = new JPanel(new GridBagLayout()); p.setBorder(new EmptyBorder(10,10,10,10));
        GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(5,5,5,5); c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx=0;c.gridy=0;p.add(new JLabel("Login ID:"),c);
        c.gridx=1;p.add(user,c);
        c.gridx=0;c.gridy=1;p.add(new JLabel("Password:"),c);
        c.gridx=1;p.add(pass,c);
        JButton b = new JButton("Login");
        b.addActionListener(e -> {
            if (ORSUtil.checkLogin(user.getText().trim(), new String(pass.getPassword()))) {
                dispose();
                new ORSMainFrame(user.getText().trim()).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        c.gridx=0;c.gridy=2;c.gridwidth=2;p.add(b,c);
        add(p);
    }
}

class ORSMainFrame extends JFrame {
    String loginId;
    JTabbedPane tabs = new JTabbedPane();

    ORSMainFrame(String loginId) {
        super("Online Reservation System – Logged in as "+loginId);
        this.loginId = loginId;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600); setLocationRelativeTo(null);

        tabs.addTab("Reservation", new ReservationPanel());
        tabs.addTab("Cancellation", new CancellationPanel());
        tabs.addTab("All Bookings", new ViewAllPanel());
        add(tabs);
    }
}

class ReservationPanel extends JPanel {
    JTextField name = new JTextField(15);
    JTextField age = new JTextField(5);
    JTextField trainNo = new JTextField(8);
    JTextField trainName = new JTextField(12);
    JComboBox<String> cls = new JComboBox<>(new String[]{"Sleeper","3A","2A","1A"});
    JTextField from = new JTextField(10), to = new JTextField(10);
    JFormattedTextField date = new JFormattedTextField(new SimpleDateFormat("yyyy-MM-dd"));

    ReservationPanel() {
        setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridBagLayout()); f.setBorder(new EmptyBorder(10,10,10,10));
        GridBagConstraints c = new GridBagConstraints(); c.insets=new Insets(6,6,6,6); c.fill=GridBagConstraints.HORIZONTAL;
        int y=0;
        c.gridx=0;c.gridy=y;f.add(new JLabel("Passenger Name"),c); c.gridx=1;f.add(name,c); y++;
        c.gridx=0;c.gridy=y;f.add(new JLabel("Age"),c); c.gridx=1;f.add(age,c); y++;
        c.gridx=0;c.gridy=y;f.add(new JLabel("Train No"),c); c.gridx=1;f.add(trainNo,c); y++;
        c.gridx=0;c.gridy=y;f.add(new JLabel("Train Name (auto if known)"),c); c.gridx=1;f.add(trainName,c); y++;
        c.gridx=0;c.gridy=y;f.add(new JLabel("Class"),c); c.gridx=1;f.add(cls,c); y++;
        c.gridx=0;c.gridy=y;f.add(new JLabel("Journey Date (yyyy-MM-dd)"),c); c.gridx=1;date.setValue(new Date()); f.add(date,c); y++;
        c.gridx=0;c.gridy=y;f.add(new JLabel("From"),c); c.gridx=1;f.add(from,c); y++;
        c.gridx=0;c.gridy=y;f.add(new JLabel("To"),c); c.gridx=1;f.add(to,c); y++;

        JButton reserve = new JButton("Reserve Ticket");
        reserve.addActionListener(e -> doReserve());
        c.gridx=0;c.gridy=y;c.gridwidth=2;f.add(reserve,c);
        add(f, BorderLayout.NORTH);

        trainNo.addFocusListener(new FocusAdapter(){
            public void focusLost(FocusEvent e){
                Map<String,String> map = new HashMap<>();
                map.put("12627","Karnataka Express");
                map.put("16592","Hampi Express");
                if (map.containsKey(trainNo.getText().trim())) trainName.setText(map.get(trainNo.getText().trim()));
            }
        });
    }

    void doReserve(){
        String n=name.getText().trim(); String a=age.getText().trim(); String tn=trainNo.getText().trim();
        String tnm=trainName.getText().trim(); String cl=(String)cls.getSelectedItem();
        String fr=from.getText().trim(); String toS=to.getText().trim(); String dt=String.valueOf(date.getText());
        if(n.isEmpty()||a.isEmpty()||tn.isEmpty()||cl==null||fr.isEmpty()||toS.isEmpty()||dt.isEmpty()){
            JOptionPane.showMessageDialog(this,"All fields are required","Warn",JOptionPane.WARNING_MESSAGE); return; }
        try{ Integer.parseInt(a);}catch(Exception ex){ JOptionPane.showMessageDialog(this,"Age must be number"); return; }
        String pnr = ORSUtil.genPNR();
        String row = String.join(",", pnr,n,a,tn,tnm,cl,dt,fr,toS);
        try(FileWriter fw = new FileWriter(ORSUtil.RES,true)){
            fw.write(row+"\n");
        }catch(IOException ex){ JOptionPane.showMessageDialog(this,"Save failed: "+ex.getMessage()); return; }
        JOptionPane.showMessageDialog(this,"Reserved! Your PNR: "+pnr);
        name.setText(""); age.setText(""); trainNo.setText(""); trainName.setText(""); from.setText(""); to.setText("");
    }
}

class CancellationPanel extends JPanel {
    JTextField pnr = new JTextField(15);
    JTextArea details = new JTextArea(6,40);

    CancellationPanel(){
        setLayout(new BorderLayout());
        JPanel top = new JPanel(); top.add(new JLabel("Enter PNR:")); top.add(pnr);
        JButton find = new JButton("Find"); JButton cancel = new JButton("Cancel Ticket"); cancel.setEnabled(false);
        top.add(find); top.add(cancel); add(top,BorderLayout.NORTH);
        details.setEditable(false); add(new JScrollPane(details));

        find.addActionListener(e->{
            String id = pnr.getText().trim();
            if(id.isEmpty()){JOptionPane.showMessageDialog(this,"Enter PNR");return;}
            try{ List<String> lines = Files.readAllLines(ORSUtil.RES.toPath());
                 for(String s:lines){ if(s.startsWith(id+",")){ details.setText(s); cancel.setEnabled(true); return; } }
                 details.setText("No booking found."); cancel.setEnabled(false);
            }catch(IOException ex){details.setText("Error: "+ex.getMessage());}
        });
        cancel.addActionListener(e->{
            String id = pnr.getText().trim();
            int ok = JOptionPane.showConfirmDialog(this,"Confirm cancellation for "+id+"?","Confirm",JOptionPane.OK_CANCEL_OPTION);
            if(ok==JOptionPane.OK_OPTION){
                try{
                    List<String> lines = Files.readAllLines(ORSUtil.RES.toPath());
                    List<String> out = new ArrayList<>();
                    for(String s:lines){ if(!s.startsWith(id+",")) out.add(s); }
                    Files.write(ORSUtil.RES.toPath(), out);
                    details.setText("Cancelled successfully.");
                }catch(IOException ex){details.setText("Error: "+ex.getMessage());}
            }
        });
    }
}

class ViewAllPanel extends JPanel {
    DefaultTableModel model = new DefaultTableModel(new String[]{"PNR","Name","Age","TrainNo","TrainName","Class","Date","From","To"},0);
    JTable table = new JTable(model);
    ViewAllPanel(){
        setLayout(new BorderLayout());
        JButton refresh = new JButton("Refresh"); refresh.addActionListener(e->load());
        add(refresh,BorderLayout.NORTH); add(new JScrollPane(table));
        load();
    }
    void load(){
        model.setRowCount(0);
        try(BufferedReader br = new BufferedReader(new FileReader(ORSUtil.RES))){
            String s; while((s=br.readLine())!=null){ if(s.trim().isEmpty()) continue; model.addRow(s.split(",")); }
        }catch(IOException ignored){}
    }
}

