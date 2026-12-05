import java.util.HashMap;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.sql.*;
import java.time.format.DateTimeFormatter;
public class Main{
    public static void main(String[] args)
    {
        String url="jdbc:mysql://localhost:3306/TrafficPulse";
        String username="root";
        String password=System.getenv("TRAFFICPULSE_DB_PASSWORD");
        try(Connection con=DriverManager.getConnection(url,username,password))
        {
            System.out.println("MySQL connected successfully!");
        LocalDateTime now=LocalDateTime.now();
        DateTimeFormatter formatter =DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String dateTime=now.format(formatter);
        System.out.println("================================");
        System.out.println("WELCOME TO TRAFFICPULSE");
        System.out.println("    Live Traffic Monitoring System");
        System.out.println("================================");
        System.out.println("Monitor City Junction Traffic");
        Scanner sc=new Scanner(System.in);
        HashMap<String,String> trafficData= new HashMap<>();
        System.out.println("Enter city name: ");
        String city=sc.nextLine();
        System.out.println("Selected City: "+ city);
        String[] junctions={"Bus Stand Junction","Railway Station Junction","Market Junction"};
        System.out.println("\nAvailable Junctions:");
        for(int i=0;i<junctions.length;i++)
        {
            System.out.println((i+1) + "."+junctions[i]);
        }
        for(int i=1;i<=3;i++)
        {
        System.out.println("Traffic Update "+i);
        System.out.println("Select junction(1-3): ");
        int choice=sc.nextInt();
        if(choice>=1&&choice<=junctions.length)
        {
        System.out.println("Selected Junction: "+junctions[choice-1]);
        }
        else{
            System.out.println("Invalid junction choice!");
            continue;
        }
        System.out.println("\nTraffic Status:");
        System.out.println("1. Very Busy");
        System.out.println("2. Normal");
        System.out.println("3. Very Clear");
        System.out.println("Enter traffic status: ");
        int status = sc.nextInt();
        if(status<1||status>3){
            System.out.println("Invalid traffic status!");
            continue;
        }
        String traffic;
        switch(status)
        {
            case 1:
                traffic = "VERY BUSY";
                break;
            case 2:
                traffic = "NORMAL";
                break;
            case 3:
                traffic = "VERY CLEAR";
                break;
            default:
                traffic = "INVALID STATUS";
                break;
        }
        
            trafficData.put(junctions[choice-1],traffic);
            String sql="INSERT INTO traffic_data "+"(city, junction_name,traffic_status, updated_at) "+ "VALUES(?, ?, ?, ?)";
            try(PreparedStatement ps =  con.prepareStatement(sql)){
                ps.setString(1, city);
                ps.setString(2, junctions[choice-1]);
                ps.setString(3, traffic);
                ps.setTimestamp(4,Timestamp.valueOf(LocalDateTime.now()));
                ps.executeUpdate();
                System.out.println("Traffic update saved to MySQL!");
            }
            catch(SQLException e)
            {
                System.out.println("Datbase error: " + e.getMessage());
            }
    }
    System.out.println("\n===== DATABASE RECORDS =====");
    String query="SELECT * FROM traffic_data";
    try(Statement st = con.createStatement();ResultSet rs=st.executeQuery(query)){
        while(rs.next())
        {
            System.out.println("City: "+rs.getString("City"));
            System.out.println("Junction: "+rs.getString("junction_name"));
            System.out.println("Status: "+rs.getString("traffic_status"));
            System.out.println("Updated At: "+rs.getTimestamp("updated_at"));
            System.out.println("-------------------------");
        }
    }
    catch(SQLException e)
    {
        System.out.println("Database error: "+e.getMessage());
    }
        System.out.println("\n===== TRAFFIC REPORT =====");
        System.out.println("City: "+city);
        System.out.println("Updated At: "+dateTime);
        System.out.println("\n===== STORED TRAFFIC DATA =====");
        for(String junction : trafficData.keySet())
        {
            System.out.println(junction+" : "+trafficData.get(junction));
        }
        System.out.println("\n===== TRAFFIC ANALYSIS =====");
        String busiestJunction="Not available";
        int highestTraffic=0;
        String clearestJunction="Not available";
        int lowestTraffic=4;
        for(String junction : trafficData.keySet())
        {
            String currentStatus=trafficData.get(junction);
            int level=0;
            if(currentStatus.equals("VERY BUSY"))
            {
                level=3;
            }
            else if(currentStatus.equals("NORMAL"))
            {
                level=2;
            }
            else if(currentStatus.equals("VERY CLEAR"))
            {
                level=1;
            }
            if(level>highestTraffic)
            {
                highestTraffic=level;
                busiestJunction=junction;
            }
            if(level<lowestTraffic)
            {
                lowestTraffic=level;
                clearestJunction=junction;
            }
        }
        if(highestTraffic>0)
        {
            System.out.println("Busiest Junction: "+busiestJunction);
        }
        else
        {
            System.out.println("No traffic updates available.");
        }
        if(lowestTraffic<4)
        {
            System.out.println("Clearest Junction: "+clearestJunction);
        }
        sc.close();
    }
            catch(SQLException e)
        {
            System.out.println("MySQL connection failed:"+e.getMessage());
        }
    }
}