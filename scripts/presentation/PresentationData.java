import java.sql.*;
import java.time.*;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.util.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Explicit local presentation fixture replacement. Never runs during application startup. */
public class PresentationData {
 static final ZoneId TIMEZONE=ZoneId.of("Africa/Johannesburg");
 static final String ACTOR="PRESENTATION_SEED";
 static final List<String> TABLES=List.of("users","zones","smart_meters","meter_readings","usage_records","alerts","meter_link_requests","audit_events");
 static final String[] NAMES={"Zanele Dlamini","Sipho Ndlovu","Amina Jacobs","Pieter van der Merwe","Lerato Molefe","Daniel Petersen","Fatima Adams","Bongani Mokoena","Chloe Williams","Thandiwe Khumalo","Yusuf Isaacs","Nomsa Nkosi","Ethan September","Ayanda Mthembu","Mariam Hendricks","Johan Botha","Lindiwe Maseko","Luke Daniels","Kabelo Motsoeneng","Nadia Abrahams","Sibusiso Zulu","Rehana Osman","Andile Tshabalala","Nicole Meyer"};
 static final String[] STAFF={"Naledi Jacobs","Luthando Mbeki","Ayesha Davids"};
 static final String[] AREAS={"Bellville","Durbanville","Claremont","Wynberg","Gardens","Mitchells Plain","Sea Point","Athlon"};
 static final String[] DISTRICTS={"Northern Suburbs","Northern Suburbs","Southern Suburbs","Southern Suburbs","City Bowl","Cape Flats","Atlantic Seaboard","Cape Town"};
 static final String[] STREETS={"Acacia Crescent","Protea Close","Aloe Lane","Cedar Avenue","Fynbos Road","Jasmine Way","Coral Crescent","Olive Place"};
 static final String[] CODES={"7530","7550","7708","7800","8001","7785","8005","7764"};
 static final Set<String> oldUsers=new LinkedHashSet<>();
 static final Set<Integer> oldMeters=new LinkedHashSet<>(), protectedMeters=new LinkedHashSet<>();
 static final Set<String> protectedUsers=new LinkedHashSet<>();
 static final Map<String,Integer> areas=new LinkedHashMap<>();
 static Connection db;
 static LocalDate today=LocalDate.now(TIMEZONE), end=today.minusDays(1), baseline=end.minusDays(90);
 static String staffPassword,residentPassword;
 static int alertSequence=0;
 static String uid(boolean staff,int i){return "990000010"+(staff?"1":"2")+String.format(Locale.ROOT,"%03d",i);}
 static String email(String name,boolean staff){return name.toLowerCase(Locale.ROOT).replace(' ','.')+(staff?"@municipal.example":"@residents.example");}
 static String number(int i){return "CT-"+(73241000+i);}
 static String marks(int size){return String.join(",",Collections.nCopies(size,"?"));}
 static void bind(PreparedStatement s,Object... args)throws SQLException{for(int i=0;i<args.length;i++){Object o=args[i];if(o instanceof LocalDate d)s.setDate(i+1,java.sql.Date.valueOf(d));else if(o instanceof LocalDateTime d)s.setTimestamp(i+1,Timestamp.valueOf(d));else s.setObject(i+1,o);}}
 static int change(String sql,Object... args)throws SQLException{try(var s=db.prepareStatement(sql)){bind(s,args);return s.executeUpdate();}}
 static long insert(String sql,Object... args)throws SQLException{try(var s=db.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){bind(s,args);s.executeUpdate();try(var r=s.getGeneratedKeys()){if(!r.next())throw new SQLException("Missing generated ID");return r.getLong(1);}}}
 static List<List<String>> rows(String sql,Object... args)throws SQLException{var list=new ArrayList<List<String>>();try(var s=db.prepareStatement(sql)){bind(s,args);try(var r=s.executeQuery()){while(r.next()){var row=new ArrayList<String>();for(int i=1;i<=r.getMetaData().getColumnCount();i++)row.add(r.getString(i));list.add(row);}}}return list;}
 static long count(String sql,Object...args)throws SQLException{return Long.parseLong(rows(sql,args).getFirst().getFirst());}
 static void require(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
 static void audit(String actor,String action,String type,Object id,String detail,LocalDateTime at)throws SQLException{change("INSERT INTO audit_events(actor,action,resource_type,resource_id,detail,occurred_at) VALUES(?,?,?,?,?,?)",actor,action,type,String.valueOf(id),detail,at);}
 static void preflight()throws Exception{
  require(count("SELECT COUNT(*) FROM flyway_schema_history WHERE version='5' AND success=TRUE")==1,"Apply V5 before preparing presentation data.");
  for(int i=1;i<=3;i++)oldUsers.add("990000000100"+i);
  for(int i=1;i<=5;i++)oldUsers.add("990000000200"+i);
  for(var row:rows("SELECT user_id,name,email,role FROM users ORDER BY user_id")){
   String id=row.get(0);
   if(oldUsers.contains(id)){
    boolean staff=id.startsWith("9900000001");int n=Integer.parseInt(id.substring(12));
    require(row.get(1).equals(staff?"Test Municipal Staff "+n:"Test Resident "+n)&&row.get(2).equals((staff?"staff":"resident")+n+"@municipal.example.test")&&row.get(3).equals(staff?"ADMIN":"RESIDENT"),"A legacy fixture account has changed; preserve/review it before replacement: "+id);
   }else protectedUsers.add(id);
  }
  require(count("SELECT COUNT(*) FROM users WHERE user_id LIKE '990000010%' OR email LIKE '%@municipal.example' OR email LIKE '%@residents.example'")==0,"Presentation accounts already exist or namespace conflicts. No automatic reset is allowed.");
  require(count("SELECT COUNT(*) FROM smart_meters WHERE meter_number BETWEEN 'CT-73241001' AND 'CT-73241032'")==0,"Presentation meter number conflict.");
  for(var row:rows("SELECT meter_id,meter_number,house_id,user_id FROM smart_meters")){
   int id=Integer.parseInt(row.get(0));String owner=row.get(3), num=row.get(1);
   if(owner!=null&&protectedUsers.contains(owner)){protectedMeters.add(id);continue;}
   boolean oldAccount=owner!=null&&oldUsers.contains(owner);
   boolean oldInventory=num.matches("CT-000100[1-5]")&&row.get(2).equals("DEV-PROPERTY-"+num.substring(3));
   boolean oldAccountMeter=num.matches("CT-000200[1-5]")&&row.get(2).equals("DEV-ACCOUNT-PROPERTY-"+num.substring(6));
   require(!oldAccount||oldAccountMeter,"Unexpected meter belongs to an old test account; review before replacement.");
   if(oldInventory||oldAccountMeter){
    require(owner==null||oldUsers.contains(owner),"Cannot remove another account's meter.");oldMeters.add(id);
   }else protectedMeters.add(id);
  }
  for(int id:oldMeters)for(String table:List.of("meter_readings","usage_records","alerts","meter_link_requests"))
   for(var r:rows("SELECT user_id FROM "+table+" WHERE meter_id=?",id))require(r.getFirst()==null||oldUsers.contains(r.getFirst()),"Legacy meter has another resident's historical data; review required.");
  for(String area:AREAS){var matches=rows("SELECT zone_id FROM zones WHERE area=?",area);require(matches.size()==1,"Expected one existing area: "+area);areas.put(area,Integer.parseInt(matches.getFirst().getFirst()));}
  require(!protectedUsers.isEmpty(),"No protected existing users found. Review database selection.");
 }
 static String snapshotProtected()throws Exception{
  StringBuilder b=new StringBuilder();
  for(String id:protectedUsers)b.append(rows("SELECT * FROM users WHERE user_id=?",id));
  for(int id:protectedMeters)b.append(rows("SELECT * FROM smart_meters WHERE meter_id=?",id));
  b.append(rows("SELECT * FROM zones ORDER BY zone_id"));
  for(String table:List.of("meter_readings","usage_records","alerts","meter_link_requests")){
   String idCol=switch(table){case "meter_readings"->"reading_id";case "usage_records"->"usage_id";case "alerts"->"alert_id";default->"request_id";};
   b.append(rows("SELECT * FROM "+table+" WHERE "+protectedWhere()+" ORDER BY "+idCol,protectedArgs()));
  }
  return b.toString();
 }
 static String protectedWhere(){return "user_id IN ("+marks(protectedUsers.size())+")"+(protectedMeters.isEmpty()?"":" OR meter_id IN ("+marks(protectedMeters.size())+")");}
 static Object[] protectedArgs(){var a=new ArrayList<Object>(protectedUsers);a.addAll(protectedMeters);return a.toArray();}
 static void privateWrite(Path p,String text)throws Exception{Files.createDirectories(p.getParent());Files.createFile(p,PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));Files.writeString(p,text);}
 static void backup(Path path)throws Exception{
  var tables=new ArrayList<String>();try(var r=db.getMetaData().getTables(db.getCatalog(),null,"%",new String[]{"TABLE"})){while(r.next())tables.add(r.getString("TABLE_NAME"));}
  StringBuilder dump=new StringBuilder("-- Private pre-presentation backup. Restore to a separate empty database.\nSET FOREIGN_KEY_CHECKS=0;\n");
  for(String table:tables){String q="`"+table.replace("`","``")+"`";try(var s=db.createStatement();var r=s.executeQuery("SHOW CREATE TABLE "+q)){r.next();dump.append(r.getString(2)).append(";\n");}
   try(var s=db.createStatement();var r=s.executeQuery("SELECT * FROM "+q)){var md=r.getMetaData();while(r.next()){
    dump.append("INSERT INTO ").append(q).append(" (");for(int i=1;i<=md.getColumnCount();i++){if(i>1)dump.append(',');dump.append('`').append(md.getColumnName(i)).append('`');}dump.append(") VALUES (");
    for(int i=1;i<=md.getColumnCount();i++){if(i>1)dump.append(',');Object v=r.getObject(i);if(v==null)dump.append("NULL");else if(v instanceof Boolean)dump.append((Boolean)v?"TRUE":"FALSE");else if(v instanceof Number)dump.append(v);else dump.append("CONVERT(X'").append(HexFormat.of().formatHex(r.getString(i).getBytes(java.nio.charset.StandardCharsets.UTF_8))).append("' USING utf8mb4)");}dump.append(");\n");
   }}
  }dump.append("SET FOREIGN_KEY_CHECKS=1;\n");privateWrite(path,dump.toString());
 }
 static void removeLegacy()throws Exception{
  var args=new ArrayList<Object>(oldUsers);args.addAll(oldMeters);
  String where="user_id IN ("+marks(oldUsers.size())+")"+(oldMeters.isEmpty()?"":" OR meter_id IN ("+marks(oldMeters.size())+")");
  for(String table:List.of("alerts","usage_records","meter_readings","meter_link_requests"))change("DELETE FROM "+table+" WHERE "+where,args.toArray());
  if(!oldMeters.isEmpty())change("DELETE FROM smart_meters WHERE meter_id IN ("+marks(oldMeters.size())+")",oldMeters.toArray());
  change("DELETE FROM users WHERE user_id IN ("+marks(oldUsers.size())+")",oldUsers.toArray());
 }
 static void addUser(String id,String name,String role,int zone,String street,String suburb,String postal,String hash)throws Exception{
  change("INSERT INTO users(user_id,name,email,password,zone_id,street_number,street_name,suburb,city,postal_code,registered_at,role,version) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,0)",id,name,email(name,role.equals("ADMIN")),hash,zone,role.equals("ADMIN")?"1":String.valueOf(8+2*Integer.parseInt(id.substring(10))),street,suburb,"Cape Town",postal,baseline.minusDays(45).atTime(10,0),role);
  audit(ACTOR,"PRESENTATION_ACCOUNT_SEEDED","USER",id,"Fictional presentation "+role+" account created.",LocalDateTime.now(TIMEZONE));
 }
 static int addMeter(int i,int zone,String owner,String status)throws Exception{
  int id=(int)insert("INSERT INTO smart_meters(meter_number,zone_id,house_id,user_id,last_reading_kwh,row_version,assignment_version,status) VALUES(?,?,?,?,0,0,?,?)",number(i),zone,"PROP-"+String.format(Locale.ROOT,"%08d",61020000+i),owner,owner==null?0:1,status);
  audit(ACTOR,"METER_PROVISIONED","METER",id,"Synthetic presentation meter provisioned.",baseline.minusDays(25).atTime(9,0));return id;
 }
 static void request(String user,int meter,String status,int daysAgo)throws Exception{
  boolean pending=status.equals("PENDING");var at=today.minusDays(daysAgo).atTime(10,0);
  long id=insert("INSERT INTO meter_link_requests(user_id,meter_id,status,requested_at,reviewed_at,reviewed_by,review_note,pending_user_id,pending_meter_id,version) VALUES(?,?,?,?,?,?,?,?,?,0)",user,meter,status,at,pending?null:at.plusHours(3),pending?null:uid(true,1),pending?null:status.equals("APPROVED")?"Presentation scenario: property and meter references verified for this fictional account.":"Presentation scenario: property reference differs from the supplied address. Updated documentation requested.",pending?user:null,pending?meter:null);
  audit(user,"METER_LINK_REQUESTED","METER_REQUEST",id,"Synthetic meter assignment requested.",at);
  if(!pending){audit(uid(true,1),"METER_LINK_"+status,"METER_REQUEST",id,"Presentation review recorded.",at.plusHours(3));if(status.equals("APPROVED"))audit(uid(true,1),"METER_ASSIGNED","METER",meter,"Assigned to fictional resident "+user,at.plusHours(3));}
 }
 static void alert(int meter,String user,String type,String message,LocalDateTime at,boolean ack,boolean resolved)throws Exception{
  long id=insert("INSERT INTO alerts(type,message,timestamp,user_id,meter_id,acknowledged,acknowledged_at,version,resolved,resolved_at,resolved_by,resolution_note) VALUES(?,?,?,?,?,?,?,0,?,?,?,?)",type,message,at,user,meter,ack,ack?at.plusHours(2):null,resolved,resolved?at.plusHours(5):null,resolved?uid(true,2):null,resolved?"Presentation scenario: reviewed usage with the resident; follow-up completed.":null);
  if(resolved)audit(uid(true,2),"ALERT_RESOLVED","ALERT",id,"Synthetic scenario reviewed and closed.",at.plusHours(5));
 }
 static double round(double x){return Math.round(x*100.0)/100.0;}
 static void history(int index,int meter,String user)throws Exception{
  if(index==20)return; // An assigned installation awaiting its first reading.
  LocalDate last=index==18?end.minusDays(5):index==19?end.minusDays(9):end;
  double counter=round(4300+index*873.27);
  change("INSERT INTO meter_readings(meter_id,user_id,assignment_version,cumulative_kwh,recorded_at,reading_date) VALUES(?,?,1,?,?,?)",meter,user,counter,baseline.atTime(7,0),baseline);
  Random random=new Random(7300+index);
  double dailyBase=7.2+(index%8)*1.55;
  for(LocalDate date=baseline.plusDays(1);!date.isAfter(last);date=date.plusDays(1)){
   boolean weekend=date.getDayOfWeek().getValue()>=6;
   double consumption=round(dailyBase*(weekend?1.14:1.0)*(0.85+random.nextDouble()*0.30)*(1.0+0.045*Math.sin(date.getDayOfYear()/14.0)));
   // Isolated, reproducible high-use days for a useful alert workflow.
   if((index==1||index==7||index==11)&&date.equals(end.minusDays(index==1?1:3)))consumption=round(36.0+index*1.37);
   if((index==3||index==9)&&date.equals(end.minusDays(14)))consumption=round(33.0+index*0.9);
   counter=round(counter+consumption);
   change("INSERT INTO meter_readings(meter_id,user_id,assignment_version,cumulative_kwh,recorded_at,reading_date) VALUES(?,?,1,?,?,?)",meter,user,counter,date.atTime(7,0),date);
   change("INSERT INTO usage_records(user_id,meter_id,period_start,period_end,usage_kwh,zone_id) VALUES(?,?,?,?,?,?)",user,meter,date,date,consumption,areas.get(AREAS[(index-1)%8]));
   if(consumption>30){boolean resolved=date.isBefore(end.minusDays(7));boolean ack=resolved||index==7;
    alert(meter,user,"HIGH_USAGE",String.format(Locale.ROOT,"Average use of %.2f kWh/day exceeds your 30.00 kWh/day threshold for %s to %s.",consumption,date,date),date.atTime(7,0),ack,resolved);alertSequence++;
   }
  }
  change("UPDATE smart_meters SET last_reading_kwh=?,last_reading_at=? WHERE meter_id=?",counter,last.atTime(7,0),meter);
 }
 static void seed(String staffHash,String residentHash)throws Exception{
  for(int i=1;i<=3;i++)addUser(uid(true,i),STAFF[i-1],"ADMIN",areas.get("Bellville"),"Civic Centre Road","Bellville","7530",staffHash);
  for(int i=1;i<=24;i++){
   int a=(i-1)%8;String user=uid(false,i);addUser(user,NAMES[i-1],"RESIDENT",areas.get(AREAS[a]),STREETS[a],AREAS[a],CODES[a],residentHash);
   int meter=addMeter(i,areas.get(AREAS[a]),i<=20?user:null,i<=20?"ACTIVE":"INACTIVE");
   if(i<=20){request(user,meter,"APPROVED",110);history(i,meter,user);}else request(user,meter,i==24?"REJECTED":"PENDING",i-20);
  }
  for(int i=25;i<=32;i++){
   String status=i<=29?"INACTIVE":i<=31?"FAULTY":"RETIRED";
   int meter=addMeter(i,areas.get(AREAS[(i-1)%8]),null,status);
   if(status.equals("FAULTY")){
    audit(uid(true,2),"METER_STATUS_CHANGED","METER",meter,"INACTIVE → FAULTY: Synthetic inspection identified "+(i==30?"a damaged display; replacement scheduled.":"an enclosure seal fault; inspection booked."),today.minusDays(2).atTime(11,0));
    alert(meter,null,"METER_INSPECTION","Presentation inspection scenario: "+(i==30?"meter display damaged. Replacement awaiting scheduling.":"enclosure seal requires inspection. Meter unavailable for assignment."),today.minusDays(2).atTime(11,0),false,false);
   }else if(status.equals("RETIRED"))audit(uid(true,2),"METER_STATUS_CHANGED","METER",meter,"INACTIVE → RETIRED: Fictional end-of-service replacement scenario.",today.minusDays(12).atTime(11,0));
  }
 }
 static void validate(String protectedSnapshot)throws Exception{
  require(protectedSnapshot.equals(snapshotProtected()),"Protected existing users or linked records changed. Rolling back.");
  require(count("SELECT COUNT(*) FROM users WHERE user_id LIKE '990000010%'")==27,"Expected 27 presentation accounts.");
  require(count("SELECT COUNT(*) FROM smart_meters WHERE meter_number BETWEEN 'CT-73241001' AND 'CT-73241032'")==32,"Expected 32 presentation meters.");
  require(count("SELECT COUNT(*) FROM smart_meters WHERE (status='ACTIVE' AND user_id IS NULL) OR (status='INACTIVE' AND user_id IS NOT NULL)")==0,"Assignment/status contradiction.");
  require(count("SELECT COUNT(*) FROM smart_meters m WHERE m.user_id LIKE '9900000102%' AND m.status='ACTIVE'")==20,"Expected 20 assigned presentation meters.");
  require(count("SELECT COUNT(*) FROM meter_link_requests WHERE pending_user_id LIKE '990000010%' AND status='PENDING'")==3,"Expected three pending requests.");
  require(count("SELECT COUNT(*) FROM users WHERE user_id IN ("+marks(oldUsers.size())+")",oldUsers.toArray())==0,"Old test users remain.");
  require(count("SELECT COUNT(*) FROM usage_records u JOIN smart_meters m ON m.meter_id=u.meter_id WHERE u.user_id LIKE '990000010%' AND (u.zone_id<>m.zone_id OR u.usage_kwh<0 OR u.period_end<u.period_start)")==0,"Invalid presentation consumption.");
  require(count("SELECT COUNT(*) FROM usage_records u JOIN meter_readings a ON a.meter_id=u.meter_id AND a.reading_date=DATE_SUB(u.period_start,INTERVAL 1 DAY) JOIN meter_readings b ON b.meter_id=u.meter_id AND b.reading_date=u.period_end WHERE u.user_id LIKE '990000010%' AND ABS((b.cumulative_kwh-a.cumulative_kwh)-u.usage_kwh)>0.001")==0,"Consumption differs from cumulative readings.");
  require(count("SELECT COUNT(*) FROM meter_link_requests r JOIN smart_meters m ON m.meter_id=r.meter_id WHERE r.user_id LIKE '990000010%' AND ((r.status='PENDING' AND (m.user_id IS NOT NULL OR m.status<>'INACTIVE')) OR (r.status='APPROVED' AND m.user_id<>r.user_id))")==0,"Request and assignment mismatch.");
 }
 static String credentials(){
  var b=new StringBuilder("# Local presentation accounts\n\nAll accounts below represent fictional people. IDs are synthetic identifiers, not verified national IDs. Domains use reserved .example names. Existing real users/passwords are unchanged.\n\nStaff password: `"+staffPassword+"`\n\nResident password: `"+residentPassword+"`\n\n| Role | Name | Login ID | Meter/scenario |\n|---|---|---|---|\n");
  for(int i=1;i<=3;i++)b.append("| ADMIN | ").append(STAFF[i-1]).append(" | ").append(uid(true,i)).append(" | Municipal portal |\n");
  for(int i=1;i<=24;i++)b.append("| RESIDENT | ").append(NAMES[i-1]).append(" | ").append(uid(false,i)).append(" | ").append(number(i)).append(i<=17?" / usage history":i<=19?" / stale readings":i==20?" / first reading pending":i<=23?" / approval pending":" / rejected request").append(" |\n");
  return b.toString();
 }
 public static void main(String[] args)throws Exception{
  boolean apply=Arrays.asList(args).contains("--apply");
  boolean rollback=Arrays.asList(args).contains("--validate-rollback");
  require(apply!=rollback,"Use exactly one of --apply or --validate-rollback. Preview validation rolls all row changes back.");
  Path root=Path.of(System.getProperty("user.dir")).toAbsolutePath();require(Files.exists(root.resolve("emsystem/pom.xml")),"Run from repository root.");
  var random=new SecureRandom();staffPassword="Staff-"+HexFormat.of().formatHex(random.generateSeed(7))+"9!";residentPassword="Home-"+HexFormat.of().formatHex(random.generateSeed(7))+"9!";
  var encoder=new BCryptPasswordEncoder();String staffHash=encoder.encode(staffPassword),residentHash=encoder.encode(residentPassword);
  String databaseUrl=System.getenv().getOrDefault("DATABASE_URL","jdbc:mysql://localhost:3306/emsystem?serverTimezone=Africa/Johannesburg");
  require(databaseUrl.matches("jdbc:mysql://(localhost|127[.]0[.]0[.]1|\\[::1\\])(:[0-9]+)?/.*"),"Presentation replacement is restricted to a loopback MySQL host.");
  String stamp=LocalDateTime.now(TIMEZONE).format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
  Path backup=root.resolve(".local-backups/emsystem-before-presentation-"+stamp+".sql"),logins=root.resolve(".local-backups/presentation-logins-"+stamp+".md");
  try(var connection=DriverManager.getConnection(databaseUrl,System.getenv().getOrDefault("MYSQL_USER","root"),System.getenv().getOrDefault("MYSQL_PASSWORD","password"))){
   db=connection;require(db.getMetaData().getDatabaseProductName().equals("MySQL"),"This maintenance job expects local MySQL.");
   db.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);db.setAutoCommit(false);
   try{
    // Freeze the relevant rows while backing up and replacing this small local dataset.
    for(String table:TABLES)rows("SELECT * FROM "+table+" FOR UPDATE");
    preflight();String snapshot=snapshotProtected();
    backup(backup);
    removeLegacy();seed(staffHash,residentHash);validate(snapshot);
    System.out.println("Protected existing users: "+protectedUsers.size()+"; preserved meters: "+protectedMeters.size());
    System.out.println("Presentation rows: 27 users, 32 meters, "+count("SELECT COUNT(*) FROM meter_readings WHERE user_id LIKE '990000010%'")+" readings, "+count("SELECT COUNT(*) FROM usage_records WHERE user_id LIKE '990000010%'")+" usage intervals, "+alertSequence+" high-use alerts.");
    System.out.println("Reading period: "+baseline+" to "+end+". Pending approvals: 3; faulty unassigned: 2; retired unassigned: 1.");
    if(apply){privateWrite(logins,credentials());audit(ACTOR,"PRESENTATION_DATA_PREPARED","DATASET","2026-11", "Replaced known legacy fixtures with fictional named accounts and coherent consumption. Existing accounts and linked records verified unchanged. Historical audit retained.",LocalDateTime.now(TIMEZONE));db.commit();System.out.println("COMMITTED. Credentials file: "+logins);}
    else{db.rollback();System.out.println("VALIDATED AND ROLLED BACK. No fixture row changes committed. AUTO_INCREMENT sequences may have gaps.");}
    System.out.println("Private backup: "+backup);
   }catch(Exception error){db.rollback();throw error;}
  }
 }
}
