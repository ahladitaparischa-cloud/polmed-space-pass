package id.polmed.spacepass.view;

import id.polmed.spacepass.model.*;
import id.polmed.spacepass.basisdata.KoneksiDB;
import id.polmed.spacepass.util.PasswordUtil;
import id.polmed.spacepass.controller.FasilitasController;
import id.polmed.spacepass.exception.DataTidakValidException;
import javax.swing.*;import javax.swing.table.*;import java.awt.*;import java.sql.*;import java.time.*;import java.time.format.DateTimeFormatter;import java.util.*;import java.io.*;import java.nio.file.*;import java.util.UUID;
import com.google.zxing.*;import com.google.zxing.client.j2se.MatrixToImageWriter;import com.google.zxing.qrcode.QRCodeWriter;
import org.apache.pdfbox.pdmodel.*;import org.apache.pdfbox.pdmodel.common.PDRectangle;import org.apache.pdfbox.pdmodel.font.PDType1Font;import org.apache.pdfbox.pdmodel.font.Standard14Fonts;import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/** Dashboard modular Polmed Space Pass. Atribusi AI: rancangan tab CRUD, peminjaman, persetujuan, surat digital, dan laporan. */
public class DashboardFrame extends JFrame {
 private final FasilitasController fasilitasCtl=new FasilitasController();
 private final Pengguna user; private final Color wine=new Color(125,42,67); private final Color cream=new Color(250,246,244);
 public DashboardFrame(Pengguna p){user=p;setTitle("Polmed Space Pass | Dashboard");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1180,760);setLocationRelativeTo(null);getContentPane().setBackground(cream);
  JPanel head=new Gradasi(new BorderLayout());head.setBackground(wine);head.setBorder(BorderFactory.createEmptyBorder(18,24,12,24));JLabel title=new JLabel("POLMED SPACE PASS");title.setFont(new Font("SansSerif",Font.BOLD,26));title.setForeground(Color.WHITE);JLabel who=new JLabel("Selamat datang, "+p.getNama()+"  |  "+p.getJenisPengguna());who.setForeground(Color.WHITE);head.add(title,BorderLayout.NORTH);head.add(who,BorderLayout.SOUTH);
  JTabbedPane tabs=new JTabbedPane();tabs.addTab("Ringkasan",home());tabs.addTab("Fasilitas",facilities());tabs.addTab("Peminjaman",loans());tabs.addTab("Persetujuan",approvals());tabs.addTab("Surat Digital",letters());tabs.addTab("Pengembalian",returns());tabs.addTab("Pengguna",users());tabs.addTab("Laporan",reports());
  if(user.getRole()!=Role.ADMIN_PRODI){for(int i=tabs.getTabCount()-1;i>=0;i--){String t=tabs.getTitleAt(i);if(Set.of("Persetujuan","Pengguna","Laporan","Pengembalian").contains(t))tabs.removeTabAt(i);}}
  add(head,BorderLayout.NORTH);add(tabs,BorderLayout.CENTER);
Tema.hias(getContentPane());
tabs.addChangeListener(e->{if(tabs.getSelectedIndex()==0){JPanel baru=home();Tema.hias(baru);tabs.setComponentAt(0,baru);}});}
 private Connection conn()throws SQLException{return KoneksiDB.getInstance().getConnection();}
 private JPanel home(){return new Beranda(user);}
 private String count(String sql){try(Connection c=conn();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){return r.next()?r.getString(1):"0";}catch(Exception e){return "—";}}

 // Atribusi AI (Claude): tab Fasilitas dipindah ke FasilitasController/FasilitasDAO; tampilan tidak lagi menulis SQL fasilitas.
 private JPanel facilities(){
  JPanel p=base();
  String[] cols={"ID","Kode","Nama","Jenis","Kategori","Lokasi","Jumlah","Kapasitas","Kondisi","Aktif"};
  JTable table=new JTable(modelFasilitas(cols));
  p.add(new JScrollPane(table),BorderLayout.CENTER);
  JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
  JButton add=btn("Tambah fasilitas"),edit=btn("Ubah"),del=btn("Nonaktifkan"),refresh=btn("Muat ulang");
  if(user.getRole()==Role.ADMIN_PRODI){actions.add(add);actions.add(edit);actions.add(del);}
  actions.add(refresh);p.add(actions,BorderLayout.SOUTH);
  refresh.addActionListener(e->table.setModel(modelFasilitas(cols)));
  add.addActionListener(e->{facilityDialog(null);table.setModel(modelFasilitas(cols));});
  edit.addActionListener(e->{int r=table.getSelectedRow();if(r>=0){facilityDialog(((Number)table.getValueAt(r,0)).longValue());table.setModel(modelFasilitas(cols));}else warn();});
  del.addActionListener(e->{int r=table.getSelectedRow();if(r<0){warn();return;}
   if(JOptionPane.showConfirmDialog(this,"Nonaktifkan fasilitas ini?","Konfirmasi",0)!=0)return;
   try{fasilitasCtl.nonaktifkan(((Number)table.getValueAt(r,0)).longValue());ok("Perubahan disimpan.");}catch(Exception ex){error(ex);}
   table.setModel(modelFasilitas(cols));});
  return p;}
 private DefaultTableModel modelFasilitas(String[] cols){
  DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
  try{for(Fasilitas f:fasilitasCtl.daftar())m.addRow(new Object[]{f.getId(),f.getKode(),f.getNama(),f.getJenis(),f.getKategori().getNama(),f.getLokasi(),f.getJumlahUnit(),f.getKapasitas()==null?"-":f.getKapasitas(),f.getKondisi(),f.labelStatus()});}
  catch(Exception e){m.addRow(new Object[]{"Gagal memuat: "+e.getMessage()});}
  return m;}
 private void facilityDialog(Long id){
  JTextField kode=new JTextField(),nama=new JTextField(),lok=new JTextField(),jumlah=new JTextField("1"),kap=new JTextField();
  JComboBox<String> jenis=new JComboBox<>(new String[]{"ALAT","RUANG"}),kondisi=new JComboBox<>(new String[]{"BAIK","RUSAK","PERAWATAN"});
  JComboBox<KategoriFasilitas> kategori=new JComboBox<>();
  try{
   for(KategoriFasilitas k:fasilitasCtl.kategori())kategori.addItem(k);
   if(id!=null){
    Fasilitas lama=fasilitasCtl.cari(id).orElseThrow(()->new DataTidakValidException("Fasilitas tidak ditemukan."));
    kode.setText(lama.getKode());nama.setText(lama.getNama());lok.setText(lama.getLokasi());jumlah.setText(String.valueOf(lama.getJumlahUnit()));
    kap.setText(lama.getKapasitas()==null?"":String.valueOf(lama.getKapasitas()));jenis.setSelectedItem(lama.getJenis());kondisi.setSelectedItem(lama.getKondisi());
    for(int i=0;i<kategori.getItemCount();i++)if(kategori.getItemAt(i).getId()==lama.getKategori().getId())kategori.setSelectedIndex(i);
   }
  }catch(Exception e){error(e);return;}
  Object[] f={"Kode",kode,"Nama fasilitas",nama,"Jenis",jenis,"Kategori",kategori,"Lokasi (Gedung/ruang)",lok,"Jumlah unit",jumlah,"Kapasitas (khusus ruang)",kap,"Kondisi",kondisi};
  if(JOptionPane.showConfirmDialog(this,f,id==null?"Tambah fasilitas":"Ubah fasilitas",JOptionPane.OK_CANCEL_OPTION)!=0)return;
  try{
   int n=FasilitasController.angka(jumlah.getText(),"Jumlah unit");
   Integer kapasitas=FasilitasController.angkaOpsional(kap.getText(),"Kapasitas");
   fasilitasCtl.simpan(new Fasilitas(id==null?0:id,kode.getText().trim(),nama.getText().trim(),(String)jenis.getSelectedItem(),(KategoriFasilitas)kategori.getSelectedItem(),lok.getText().trim(),n,kapasitas,(String)kondisi.getSelectedItem(),true));
   ok("Data fasilitas disimpan.");
  }catch(Exception e){error(e);}
 }
 private JPanel loans(){JPanel p=base();String[] cols={"ID","Kode","Pemohon","Kegiatan","Status","Diajukan"};JTable t=new JTable(model(cols,loanSql()));p.add(new JScrollPane(t),BorderLayout.CENTER);JPanel a=new JPanel(new FlowLayout(FlowLayout.LEFT));JButton create=btn("Ajukan peminjaman"),refresh=btn("Muat ulang");a.add(create);
JButton batal=btn("Batalkan"),serah=btn("Serahkan"),riwayat=btn("Riwayat");
a.add(batal);a.add(riwayat);if(user.getRole()==Role.ADMIN_PRODI)a.add(serah);
var svc=new id.polmed.spacepass.service.PeminjamanService();
batal.addActionListener(e->{int r=t.getSelectedRow();if(r<0){warn();return;}
if(JOptionPane.showConfirmDialog(this,"Batalkan pengajuan ini?","Konfirmasi",0)!=0)return;
try{svc.batalkan(((Number)t.getValueAt(r,0)).longValue(),user);ok("Dibatalkan.");}catch(Exception ex){error(ex);}reload(t,cols,loanSql());});
serah.addActionListener(e->{int r=t.getSelectedRow();if(r<0){warn();return;}
try{svc.serahkan(((Number)t.getValueAt(r,0)).longValue(),user);ok("Fasilitas diserahkan.");}catch(Exception ex){error(ex);}reload(t,cols,loanSql());});
riwayat.addActionListener(e->{int r=t.getSelectedRow();if(r<0){warn();return;}
String[] k={"Waktu","Status","Keterangan"};
JOptionPane.showMessageDialog(this,new JScrollPane(new JTable(model(k,"SELECT waktu_perubahan,status_baru,keterangan FROM riwayat_status WHERE peminjaman_id="+((Number)t.getValueAt(r,0)).longValue()+" ORDER BY id"))),"Riwayat status",-1);});a.add(refresh);p.add(a,BorderLayout.SOUTH);create.addActionListener(e->loanDialog());refresh.addActionListener(e->reload(t,cols,loanSql()));return p;}
 private String loanSql(){return "SELECT p.id,p.kode_pengajuan,u.nama,p.nama_kegiatan,p.status,p.tanggal_pengajuan FROM peminjaman p JOIN pengguna u ON u.id=p.pemohon_id "+(user.getRole()==Role.ADMIN_PRODI?"":"WHERE p.pemohon_id="+user.getId()+" ")+"ORDER BY p.id DESC";}
 private void loanDialog(){try{ArrayList<Item> fasilitas=new ArrayList<>();ArrayList<Item> hmps=new ArrayList<>();try(Connection c=conn();Statement s=c.createStatement()){ResultSet r=s.executeQuery("SELECT id,nama FROM fasilitas WHERE status_aktif=1 AND kondisi='BAIK' ORDER BY nama");while(r.next())fasilitas.add(new Item(r.getLong(1),r.getString(2)));r=s.executeQuery("SELECT id,nama FROM hmps WHERE status_aktif=1 ORDER BY nama");while(r.next())hmps.add(new Item(r.getLong(1),r.getString(2)));}if(fasilitas.isEmpty()){warnText("Belum ada fasilitas aktif yang siap dipinjam.");return;}JTextField kegiatan=new JTextField(),tujuan=new JTextField(),pj=new JTextField(user.getNama()),kontak=new JTextField(),mulai=new JTextField(LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))),selesai=new JTextField(LocalDateTime.now().plusDays(1).plusHours(2).withMinute(0).withSecond(0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));JComboBox<String> tipe=new JComboBox<>(new String[]{"INDIVIDU","HMPS"});JComboBox<Item> hm=new JComboBox<>(hmps.toArray(Item[]::new)),fa=new JComboBox<>(fasilitas.toArray(Item[]::new));JTextField qty=new JTextField("1");Object[] f={"Jenis pengajuan",tipe,"HMPS (jika pengajuan HMPS)",hm,"Kegiatan",kegiatan,"Tujuan",tujuan,"Penanggung jawab",pj,"Kontak",kontak,"Fasilitas",fa,"Jumlah unit",qty,"Mulai (yyyy-MM-dd HH:mm)",mulai,"Selesai (yyyy-MM-dd HH:mm)",selesai};if(JOptionPane.showConfirmDialog(this,f,"Form pengajuan peminjaman",JOptionPane.OK_CANCEL_OPTION)!=0)return;LocalDateTime st=LocalDateTime.parse(mulai.getText(),DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),en=LocalDateTime.parse(selesai.getText(),DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));if(!en.isAfter(st)||kegiatan.getText().isBlank()||tujuan.getText().isBlank())throw new IllegalArgumentException("Periksa kegiatan, tujuan, dan rentang waktu.");String kind=(String)tipe.getSelectedItem();if(kind.equals("HMPS")&&hm.getSelectedItem()==null)throw new IllegalArgumentException("Pilih HMPS.");long h=kind.equals("HMPS")?((Item)hm.getSelectedItem()).id:0;int n=Integer.parseInt(qty.getText());if(n<1)throw new IllegalArgumentException("Jumlah harus lebih dari nol.");String code=new id.polmed.spacepass.service.PeminjamanService().ajukan(user,kind,kind.equals("HMPS")?h:null,kegiatan.getText(),tujuan.getText(),pj.getText(),kontak.getText(),((Item)fa.getSelectedItem()).id,n,st,en);
ok("Pengajuan tersimpan dengan kode "+code);
}catch(Exception ex){error(ex);}}
 private JPanel approvals(){JPanel p=base();String[] cols={"ID","Kode","Pemohon","Kegiatan","Status","Mulai","Selesai"};String sql="SELECT p.id,p.kode_pengajuan,u.nama,p.nama_kegiatan,p.status,d.waktu_mulai,d.waktu_selesai FROM peminjaman p JOIN pengguna u ON u.id=p.pemohon_id JOIN detail_peminjaman d ON d.peminjaman_id=p.id ORDER BY p.id DESC";JTable t=new JTable(model(cols,sql));p.add(new JScrollPane(t),BorderLayout.CENTER);JPanel a=new JPanel();JButton yes=btn("Setujui"),no=btn("Tolak"),refresh=btn("Muat ulang");a.add(yes);a.add(no);a.add(refresh);p.add(a,BorderLayout.SOUTH);yes.addActionListener(e->decide(t,true));no.addActionListener(e->decide(t,false));refresh.addActionListener(e->reload(t,cols,sql));return p;}
 private void decide(JTable t,boolean approve){int r=t.getSelectedRow();if(r<0){warn();return;}long id=((Number)t.getValueAt(r,0)).longValue();String note=JOptionPane.showInputDialog(this,"Catatan keputusan (boleh kosong):");if(note==null)return;try{new id.polmed.spacepass.service.PeminjamanService().putuskan(id,user,approve,note);
ok("Keputusan tersimpan.");}catch(Exception ex){error(ex);}reload(t,new String[]{"ID","Kode","Pemohon","Kegiatan","Status","Mulai","Selesai"},"SELECT p.id,p.kode_pengajuan,u.nama,p.nama_kegiatan,p.status,d.waktu_mulai,d.waktu_selesai FROM peminjaman p JOIN pengguna u ON u.id=p.pemohon_id JOIN detail_peminjaman d ON d.peminjaman_id=p.id ORDER BY p.id DESC");}
 private JPanel letters(){JPanel p=base();String[] cols={"ID","Kode","Nomor surat","Status","File PDF"};String sql="SELECT p.id,p.kode_pengajuan,s.nomor_surat,s.status,s.lokasi_file_pdf FROM surat_digital s JOIN peminjaman p ON p.id=s.peminjaman_id "+(user.getRole()==Role.ADMIN_PRODI?"":"WHERE p.pemohon_id="+user.getId()+" ")+"ORDER BY s.id DESC";JTable t=new JTable(model(cols,sql));p.add(new JScrollPane(t),BorderLayout.CENTER);JPanel a=new JPanel();JButton gen=btn("Terbitkan PDF + QR"),verify=btn("Verifikasi kode"),refresh=btn("Muat ulang");if(user.getRole()==Role.ADMIN_PRODI)a.add(gen);a.add(verify);a.add(refresh);p.add(a,BorderLayout.SOUTH);gen.addActionListener(e->issueLetter(t));verify.addActionListener(e->{String code=JOptionPane.showInputDialog(this,"Masukkan kode verifikasi:");if(code==null)return;try(Connection c=conn();PreparedStatement s=c.prepareStatement("SELECT nomor_surat,status FROM surat_digital WHERE kode_verifikasi=?")){s.setString(1,code);ResultSet r=s.executeQuery();JOptionPane.showMessageDialog(this,r.next()?("AKTIF".equals(r.getString(2))?"SURAT VALID\n":"SURAT TIDAK BERLAKU\n")+r.getString(1)+"\nStatus: "+r.getString(2):"Kode tidak ditemukan.");}catch(Exception ex){error(ex);}});refresh.addActionListener(e->reload(t,cols,sql));return p;}
 private void issueLetter(JTable t){int r=t.getSelectedRow();if(r<0){warnText("Pilih pengajuan yang sudah disetujui pada tab Persetujuan atau gunakan ID di sini.");String val=JOptionPane.showInputDialog(this,"ID pengajuan yang disetujui:");if(val==null)return;try{issue(Long.parseLong(val));}catch(Exception ex){error(ex);}return;}try{issue(((Number)t.getValueAt(r,0)).longValue());}catch(Exception ex){error(ex);}}
 private void issue(long id)throws Exception{String code=UUID.randomUUID().toString().replace("-","").toUpperCase();String no="SPP/"+LocalDate.now().getYear()+"/"+String.format("%04d",id);String payload="POLMED SPACE PASS|"+no+"|"+code;Path dir=Paths.get("surat_digital");Files.createDirectories(dir);Path qr=dir.resolve("QR-"+id+".png"),pdf=dir.resolve(no.replace('/','-')+".pdf");var matrix=new QRCodeWriter().encode(payload,BarcodeFormat.QR_CODE,240,240);MatrixToImageWriter.writeToPath(matrix,"PNG",qr);
 String nama="",kegiatan="",kode="";try(Connection c=conn();PreparedStatement s=c.prepareStatement("SELECT p.kode_pengajuan,p.nama_kegiatan,u.nama,p.status FROM peminjaman p JOIN pengguna u ON u.id=p.pemohon_id WHERE p.id=?")){s.setLong(1,id);ResultSet r=s.executeQuery();if(!r.next())throw new SQLException("Pengajuan tidak ditemukan.");if(!r.getString("status").equals("DISETUJUI"))throw new SQLException("Surat hanya dapat diterbitkan untuk pengajuan DISETUJUI.");kode=r.getString(1);kegiatan=r.getString(2);nama=r.getString(3);}
 try(PDDocument doc=new PDDocument()){PDPage page=new PDPage(PDRectangle.A4);doc.addPage(page);try(PDPageContentStream cs=new PDPageContentStream(doc,page)){cs.beginText();cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),18);cs.newLineAtOffset(55,770);cs.showText("POLITEKNIK NEGERI MEDAN");cs.endText();String[] lines={"SURAT PERSETUJUAN PEMINJAMAN FASILITAS", "Nomor: "+no,"","Dengan ini menerangkan bahwa permohonan berikut telah DISETUJUI:","Kode pengajuan: "+kode,"Nama pemohon: "+nama,"Kegiatan: "+kegiatan,"","Surat ini diterbitkan secara digital oleh sistem Polmed Space Pass.","Kode verifikasi: "+code};int y=720;for(String line:lines){cs.beginText();cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA),11);cs.newLineAtOffset(55,y);cs.showText(line.replaceAll("[^\\x20-\\x7E]","-"));cs.endText();y-=24;}PDImageXObject img=PDImageXObject.createFromFile(qr.toString(),doc);cs.drawImage(img,55,340,130,130);}doc.save(pdf.toFile());}
 try(Connection c=conn();PreparedStatement s=c.prepareStatement("INSERT INTO surat_digital(peminjaman_id,nomor_surat,kode_verifikasi,lokasi_file_pdf) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE nomor_surat=VALUES(nomor_surat),kode_verifikasi=VALUES(kode_verifikasi),lokasi_file_pdf=VALUES(lokasi_file_pdf),status='AKTIF'")){s.setLong(1,id);s.setString(2,no);s.setString(3,code);s.setString(4,pdf.toString());s.executeUpdate();}ok("Surat dan QR berhasil dibuat: "+pdf.toAbsolutePath());}
 private JPanel returns(){
  JPanel p=base(); String[] cols={"Detail ID","Kode pengajuan","Fasilitas","Jumlah","Waktu selesai"};
  String sql="SELECT d.id,p.kode_pengajuan,f.nama,d.jumlah,d.waktu_selesai FROM detail_peminjaman d JOIN peminjaman p ON p.id=d.peminjaman_id JOIN fasilitas f ON f.id=d.fasilitas_id WHERE p.status='BERLANGSUNG' ORDER BY d.waktu_selesai";
  JTable t=new JTable(model(cols,sql)); p.add(new JScrollPane(t),BorderLayout.CENTER);
  JButton b=btn("Catat pengembalian"),refresh=btn("Muat ulang"); JPanel a=new JPanel();a.add(b);a.add(refresh);p.add(a,BorderLayout.SOUTH);
  b.addActionListener(e->{
   int r=t.getSelectedRow(); if(r<0){warn();return;}
   String[] opts={"BAIK","RUSAK","TIDAK_LENGKAP"};
   String cond=(String)JOptionPane.showInputDialog(this,"Kondisi setelah dikembalikan:","Pengembalian",JOptionPane.QUESTION_MESSAGE,null,opts,opts[0]);
   if(cond==null)return; String note=JOptionPane.showInputDialog(this,"Catatan:");
   try(Connection c=conn()){
    c.setAutoCommit(false);
    try{
     try(PreparedStatement q=c.prepareStatement("INSERT INTO pengembalian(detail_peminjaman_id,petugas_id,kondisi_sebelum,kondisi_sesudah,catatan) VALUES(?,?,?,?,?)")){
      q.setObject(1,t.getValueAt(r,0));q.setLong(2,user.getId());q.setString(3,"BAIK");q.setString(4,cond);q.setString(5,note);q.executeUpdate();
     }
     try(PreparedStatement q=c.prepareStatement("UPDATE peminjaman SET status='SELESAI' WHERE id=(SELECT peminjaman_id FROM detail_peminjaman WHERE id=?)")){
      q.setObject(1,t.getValueAt(r,0));q.executeUpdate();
     }
     try(PreparedStatement q=c.prepareStatement("INSERT INTO riwayat_status(peminjaman_id,pengguna_id,status_sebelumnya,status_baru,keterangan) SELECT peminjaman_id,?,'BERLANGSUNG','SELESAI','Fasilitas dikembalikan' FROM detail_peminjaman WHERE id=?")){
         q.setLong(1,user.getId());q.setObject(2,t.getValueAt(r,0));q.executeUpdate();
     }
     c.commit();ok("Pengembalian dicatat.");
    }catch(Exception ex){c.rollback();throw ex;}
   }catch(Exception ex){error(ex);}
   reload(t,cols,sql);
  });
  refresh.addActionListener(e->reload(t,cols,sql)); return p;
 }
 private JPanel users(){JPanel p=base();String[] cols={"ID","Login/NIM","Nama","Role","Prodi","Aktif"};String sql="SELECT p.id,p.login_id,p.nama,p.role,COALESCE(ps.kode,'-'),p.status_aktif FROM pengguna p LEFT JOIN program_studi ps ON ps.id=p.program_studi_id ORDER BY p.id DESC";JTable t=new JTable(model(cols,sql));p.add(new JScrollPane(t),BorderLayout.CENTER);JPanel a=new JPanel();JButton add=btn("Tambah pengguna"),off=btn("Nonaktifkan"),refresh=btn("Muat ulang");a.add(add);a.add(off);a.add(refresh);p.add(a,BorderLayout.SOUTH);add.addActionListener(e->userDialog());off.addActionListener(e->{int r=t.getSelectedRow();if(r<0){warn();return;}if(((Number)t.getValueAt(r,0)).longValue()==user.getId()){warnText("Tidak bisa menonaktifkan akun sendiri.");return;}update("UPDATE pengguna SET status_aktif=0 WHERE id=?",t.getValueAt(r,0));reload(t,cols,sql);});refresh.addActionListener(e->reload(t,cols,sql));return p;}
 private void userDialog(){JTextField login=new JTextField(),nim=new JTextField(),nama=new JTextField(),pass=new JPasswordField();JComboBox<String> role=new JComboBox<>(new String[]{"MAHASISWA","PENGURUS_HMPS"});JComboBox<Item> prodi=new JComboBox<>();try(Connection c=conn();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT id,kode FROM program_studi")){while(r.next())prodi.addItem(new Item(r.getLong(1),r.getString(2)));}catch(Exception e){error(e);return;}Object[] f={"Login ID",login,"NIM",nim,"Nama",nama,"Password minimal 8 karakter",pass,"Role",role,"Program studi",prodi};if(JOptionPane.showConfirmDialog(this,f,"Tambah pengguna",JOptionPane.OK_CANCEL_OPTION)!=0)return;try(Connection c=conn();PreparedStatement s=c.prepareStatement("INSERT INTO pengguna(login_id,nim,nama,password_hash,role,program_studi_id,status_aktif) VALUES(?,?,?,?,?,?,1)")){s.setString(1,login.getText().trim());if(nim.getText().isBlank())throw new IllegalArgumentException("NIM wajib diisi.");s.setString(2,nim.getText().trim());s.setString(3,nama.getText().trim());s.setString(4,PasswordUtil.hash(new String(((JPasswordField)pass).getPassword())));s.setString(5,(String)role.getSelectedItem());s.setLong(6,prodi.getItemAt(prodi.getSelectedIndex()).id);s.executeUpdate();ok("Pengguna ditambahkan.");}catch(Exception e){error(e);}}
 private JPanel reports(){JPanel p=base();String[] cols={"Status","Jumlah"};JTable t=new JTable(model(cols,"SELECT status,COUNT(*) FROM peminjaman GROUP BY status ORDER BY status"));p.add(new JScrollPane(t),BorderLayout.CENTER);JButton export=btn("Ekspor CSV");p.add(export,BorderLayout.SOUTH);export.addActionListener(e->eksporLaporan());return p;}
 private String csv(String s){return "\""+(s==null?"":s.replace("\"","\"\""))+"\"";}

 // Atribusi AI (Claude): ekspor laporan dipindah ke LaporanController dan dijalankan di SwingWorker
 // agar jendela tidak membeku; field pekerjaLaporan dipakai supaya pekerjaan bisa dihentikan saat jendela ditutup.
 private SwingWorker<Integer,Void> pekerjaLaporan;
 private void eksporLaporan(){
  if(pekerjaLaporan!=null&&!pekerjaLaporan.isDone()){warnText("Ekspor sebelumnya masih berjalan.");return;}
  JFileChooser fc=new JFileChooser();fc.setSelectedFile(new File("laporan_peminjaman.csv"));
  if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
  File tujuan=fc.getSelectedFile();
  pekerjaLaporan=new SwingWorker<Integer,Void>(){
   protected Integer doInBackground()throws Exception{return new id.polmed.spacepass.controller.LaporanController().eksporCsv(tujuan);}
   protected void done(){
    if(isCancelled())return;
    try{ok("Laporan berhasil diekspor ("+get()+" baris).");}
    catch(java.util.concurrent.ExecutionException ex){Throwable sebab=ex.getCause()==null?ex:ex.getCause();error(new Exception(sebab.getMessage()));}
    catch(InterruptedException ex){Thread.currentThread().interrupt();}
   }
  };
  pekerjaLaporan.execute();
 }
 @Override public void dispose(){if(pekerjaLaporan!=null)pekerjaLaporan.cancel(true);super.dispose();}
 private DefaultTableModel model(String[] cols,String sql){DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};try(Connection c=conn();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){while(r.next()){Object[] row=new Object[cols.length];for(int i=0;i<cols.length;i++)row[i]=r.getObject(i+1);m.addRow(row);}}catch(Exception e){m.addRow(new Object[]{"Gagal memuat: "+e.getMessage()});}return m;}
 private void reload(JTable t,String[] cols,String sql){t.setModel(model(cols,sql));}private void update(String sql,Object val){try(Connection c=conn();PreparedStatement s=c.prepareStatement(sql)){s.setObject(1,val);s.executeUpdate();ok("Perubahan disimpan.");}catch(Exception e){error(e);}}
 private JPanel base(){JPanel p=new JPanel(new BorderLayout(10,10));p.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));p.setBackground(cream);return p;}private JButton btn(String s){JButton b=new JButton(s);b.setBackground(wine);b.setForeground(Color.WHITE);b.setFocusPainted(false);return b;}private void warn(){warnText("Pilih salah satu baris terlebih dahulu.");}private void warnText(String s){JOptionPane.showMessageDialog(this,s,"Informasi",JOptionPane.INFORMATION_MESSAGE);}private void ok(String s){JOptionPane.showMessageDialog(this,s,"Berhasil",JOptionPane.INFORMATION_MESSAGE);}private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Kesalahan",JOptionPane.ERROR_MESSAGE);}private record Item(long id,String name){public String toString(){return name;}}
}
