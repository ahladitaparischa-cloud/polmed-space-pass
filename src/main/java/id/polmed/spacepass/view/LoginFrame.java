package id.polmed.spacepass.view;

import id.polmed.spacepass.dao.AutentikasiDAO;
import id.polmed.spacepass.model.Pengguna;
import id.polmed.spacepass.basisdata.KoneksiDB;
import id.polmed.spacepass.util.PasswordUtil;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private final JTextField fieldLogin = new JTextField(20);
    private final JPasswordField fieldPassword = new JPasswordField(20);
    private final JButton tombolMasuk = new JButton("Masuk");
    public LoginFrame() {
        setTitle("Polmed Space Pass | Login"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820,500); setLocationRelativeTo(null); setResizable(false);
        JPanel root=new JPanel(new GridBagLayout()); root.setBorder(BorderFactory.createEmptyBorder(24,32,24,32)); root.setBackground(new Color(250,246,244));
        JPanel form=new JPanel(new GridLayout(0,1,8,8)); form.setOpaque(false);
        JLabel title=new JLabel("POLMED SPACE PASS",SwingConstants.CENTER); title.setFont(new Font("SansSerif",Font.BOLD,24)); title.setForeground(new Color(125,42,67));
        JLabel sub=new JLabel("Digital Laboratory & Classroom Reservation",SwingConstants.CENTER); sub.setForeground(new Color(100,90,90));
        form.add(title);form.add(sub);form.add(new JLabel("NIM / Username"));form.add(fieldLogin);form.add(new JLabel("Password"));form.add(fieldPassword);
        tombolMasuk.setBackground(new Color(125,42,67));tombolMasuk.setForeground(Color.WHITE);tombolMasuk.setFocusPainted(false);form.add(tombolMasuk);
        JButton setup=new JButton("Buat Admin Pertama / Setup Akun"); setup.setBorderPainted(false);setup.setContentAreaFilled(false);setup.setForeground(new Color(125,42,67));form.add(setup);
        root.add(form);JPanel samping=new Gradasi(new GridBagLayout());samping.setPreferredSize(new Dimension(300,0));
        JLabel slogan=new JLabel("<html><div style='width:170px'><b style='font-size:20px'>Pinjam ruang dan alat jadi lebih tertib.</b><br><br>Ajukan, pantau persetujuan, dan unduh surat dalam satu aplikasi.</div></html>");slogan.setForeground(Color.WHITE);samping.add(slogan);
        JPanel luar=new JPanel(new BorderLayout());luar.add(samping,BorderLayout.WEST);luar.add(root);setContentPane(luar); Tema.hias(luar); tombolMasuk.addActionListener(e->prosesLogin());setup.addActionListener(e->buatAdmin());getRootPane().setDefaultButton(tombolMasuk);
    }
    private void prosesLogin(){String login=fieldLogin.getText().trim();String pass=new String(fieldPassword.getPassword());if(login.isBlank()||pass.isBlank()){msg("NIM/username dan password wajib diisi.");return;} tombolMasuk.setEnabled(false);
        new SwingWorker<Pengguna,Void>(){protected Pengguna doInBackground()throws SQLException{return new AutentikasiDAO().login(login,pass);}protected void done(){tombolMasuk.setEnabled(true);try{Pengguna p=get();if(p==null){JOptionPane.showMessageDialog(LoginFrame.this,"Login gagal. Periksa akun, password, atau status aktif.","Gagal",JOptionPane.WARNING_MESSAGE);return;}new DashboardFrame(p).setVisible(true);dispose();}catch(Exception ex){error(ex);}}}.execute();}
    private void buatAdmin(){JTextField username=new JTextField(),nama=new JTextField();JPasswordField p1=new JPasswordField(),p2=new JPasswordField();Object[] fields={"Username admin",username,"Nama admin",nama,"Password (minimal 8 karakter)",p1,"Ulangi password",p2};
        if(JOptionPane.showConfirmDialog(this,fields,"Setup Admin Prodi",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        String u=username.getText().trim(),n=nama.getText().trim(),a=new String(p1.getPassword()),b=new String(p2.getPassword());if(u.isBlank()||n.isBlank()||!a.equals(b)){msg("Lengkapi data dan pastikan password sama.");return;}
        try(Connection c=KoneksiDB.getInstance().getConnection();PreparedStatement cek=c.prepareStatement("SELECT COUNT(*) FROM pengguna WHERE role='ADMIN_PRODI'");){ResultSet rs=cek.executeQuery();rs.next();if(rs.getInt(1)>0){msg("Admin sudah tersedia. Gunakan akun admin yang ada.");return;}}
        catch(SQLException ex){error(ex);return;}
        try(Connection c=KoneksiDB.getInstance().getConnection();PreparedStatement ps=c.prepareStatement("INSERT INTO pengguna(login_id,nim,nama,password_hash,role,status_aktif) VALUES(?,NULL,?,?,'ADMIN_PRODI',TRUE)")){ps.setString(1,u);ps.setString(2,n);ps.setString(3,PasswordUtil.hash(a));ps.executeUpdate();msg("Admin berhasil dibuat. Silakan login.");fieldLogin.setText(u);}catch(Exception ex){error(ex);}
    }
    private void msg(String s){JOptionPane.showMessageDialog(this,s);} private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Kesalahan",JOptionPane.ERROR_MESSAGE);}
}
