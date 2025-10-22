package Project2_6613112;
/*
 * Krittin Tejasen 6613112
 * Ruaengsiri Nantavit 6613122
 * Pawanvaree Gonsup 6613255
 */
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

class Fleet {
    private int fleet;
    private int remaining_fleet;
    private int max_parcel_load;
    private String name;
    private int over_parcels = 0;

    public Fleet(int f,int maxpcl,String name)  {this.fleet = f; this.max_parcel_load = maxpcl; this.name = name; this.remaining_fleet = f;}
    public int get_Fleet()                      {return fleet;}
    public String get_Name()                    {return name;}
    public int get_max_parcels()                {return max_parcel_load;}
    public void remove_fleet(int x)             {remaining_fleet -= x;}
    public int get_remaining_fleet()            {return remaining_fleet;}
    public void set_remaining_fleet()           {remaining_fleet = fleet;}
}

class SellerThread extends Thread{
    //private int seller ;
    private int max_parcel_drop;
    private CyclicBarrier barrier;
    private int day;
    private ArrayList<DeliveryShop> deli_shop;

    public SellerThread(String name,int mpcd, ArrayList<DeliveryShop> deli, int day, CyclicBarrier bar){
        super(name); 
        this.max_parcel_drop = mpcd;
        this.deli_shop = deli;
        this.day = day;
        this.barrier = bar;
    }
    
    @Override
    public String toString() {return getName();}
    
    @Override
    public void run(){
        Random random = new Random();
        try{
            for(int i=1; i<=day; i++){
            int x = -1;
            x = barrier.await();
            if(x == 0){
                System.out.printf("%15s  >> \n",Thread.currentThread().getName());
                System.out.printf("%15s  >> %s\n",Thread.currentThread().getName(),"=".repeat(52));
                System.out.printf("%15s  >> Day %d\n",Thread.currentThread().getName(),i);
            }
            barrier.await();
            int drop = random.nextInt(max_parcel_drop+1);
            int shop = random.nextInt(deli_shop.size());
            deli_shop.get(shop).addParcel(drop);
            System.out.printf("%15s  >> drop %3d parcels  at %15s shop\n",Thread.currentThread().getName(),drop,deli_shop.get(shop).getName());
            barrier.await();
            barrier.await();
            }
        }
        catch(Exception e) {}
        
    }
}

class DeliveryShop{
    private int parcel = 0;
    private String name;
    private int SumParcels=0;
    
    public DeliveryShop(String name)                {this.name = name;}
    public String getName()                         {return name;}
    public synchronized void addParcel(int p)       {this.parcel += p; this.SumParcels+=p;}
    public synchronized void removeParcel(int p)    {this.parcel -= p;}
    public int getParcel()                          {return parcel;}
    public int getSumParcel()                       {return SumParcels;}
    @Override
    public String toString()                        {return getName();}
    public double success()                         {return ((double)(this.SumParcels-this.parcel)/(this.SumParcels));}
}

class DeliveryThread extends Thread{
    private DeliveryShop deli_shop;
    private Fleet fleet;
    private CyclicBarrier barrier;
    private int day;
    
    public DeliveryThread(String name, DeliveryShop deli, Fleet fleet,int day, CyclicBarrier bar){
        super(name);
        this.deli_shop = deli;
        this.fleet = fleet;
        this.day = day;
        this.barrier = bar;
    }
    @Override
    public String toString() {return getName();}
    
    public void CalDeliveryThread(){
        int amount_fleet = 0;
        int deliver = 0;
        if(deli_shop.getParcel()/fleet.get_max_parcels() == 0){
                if(deli_shop.getParcel()%fleet.get_max_parcels() >= (double)fleet.get_max_parcels()/2){
                    amount_fleet = 1;
                    deliver = deli_shop.getParcel()%fleet.get_max_parcels();
                }
                else{
                    amount_fleet = 0;
                    deliver = 0;
                }
            }
            else{
                if(deli_shop.getParcel()%fleet.get_max_parcels() >= (double)fleet.get_max_parcels()/2){
                    amount_fleet = (deli_shop.getParcel()/fleet.get_max_parcels())+1;
                    if(amount_fleet>=fleet.get_Fleet()){
                        amount_fleet = fleet.get_Fleet();
                        deliver = ((amount_fleet-1)*fleet.get_max_parcels()) + deli_shop.getParcel()%fleet.get_max_parcels();
                    }
                    else{
                        deliver = ((amount_fleet-1)*fleet.get_max_parcels()) + deli_shop.getParcel()%fleet.get_max_parcels();
                    }
                }
                else{
                    amount_fleet = deli_shop.getParcel()/fleet.get_max_parcels();
                   
                    if(amount_fleet >=fleet.get_Fleet()){
                        amount_fleet = fleet.get_Fleet();
                        deliver = amount_fleet*fleet.get_max_parcels();
                    }
                    else{
                        deliver = amount_fleet*fleet.get_max_parcels();
                    }
                }
            }
            if(amount_fleet <= fleet.get_remaining_fleet()){
                deli_shop.removeParcel(deliver);
                fleet.remove_fleet(amount_fleet);
            }
            else{
                amount_fleet = fleet.get_remaining_fleet();
                deliver = fleet.get_max_parcels()*amount_fleet;
                deli_shop.removeParcel(deliver);
                fleet.remove_fleet(amount_fleet);
                
            }
            System.out.printf("%15s  >> deliver %3d parcels  by %3d %-7s remaining parcels = %3d, remaining %-7s = %3d\n",Thread.currentThread().getName(),deliver,amount_fleet,fleet.get_Name(),deli_shop.getParcel(),fleet.get_Name(),fleet.get_remaining_fleet());
    }
    
    @Override
    public void run(){
        try{
            for(int i=1 ; i<=day ;i++){
                fleet.set_remaining_fleet();
                int x = -1;
                try{x = barrier.await();}catch(Exception e){}
                if(x == 0){
                    System.out.printf("%15s  >> \n",Thread.currentThread().getName());
                    System.out.printf("%15s  >> %s\n",Thread.currentThread().getName(),"=".repeat(52));
                    System.out.printf("%15s  >> Day %d\n",Thread.currentThread().getName(),i);
                }
                barrier.await();
                barrier.await();
                System.out.printf("%15s  >>      parcels to deliver = %3d\n",Thread.currentThread().getName(),deli_shop.getParcel());
                barrier.await();
                CalDeliveryThread();
            }
        }
        catch(Exception e) {}
    }
}

public class NewMain {
    public void PrintMain(int days,int bike_num,int bike_maxload,int truck_num,int truck_maxload,ArrayList<SellerThread> seller,int seller_maxdrop,ArrayList<DeliveryThread> shop) {
        System.out.printf("%15s  >> %s Parameters %s\n",Thread.currentThread().getName(),"=".repeat(20),"=".repeat(20));
        System.out.printf("%15s  >> days of simulation = %d\n",Thread.currentThread().getName(),days);
        System.out.printf("%15s  >> Bike   Fleet, total bikes  = %3d, max load = %3d parcels, min load = %3d parcels\n",Thread.currentThread().getName(),bike_num,bike_maxload,bike_maxload/2);
        System.out.printf("%15s  >> Truck  Fleet, total truck  = %3d, max load = %3d parcels, min load = %3d parcels\n",Thread.currentThread().getName(),truck_num,truck_maxload,truck_maxload/2);
        System.out.printf("%15s  >> SellerThreads     =  %s\n",Thread.currentThread().getName(),seller);
        System.out.printf("%15s  >> max parcel drop   =  %3d\n",Thread.currentThread().getName(),seller_maxdrop);
        System.out.printf("%15s  >> DeliveryThreads   =  %s\n",Thread.currentThread().getName(),shop);
    }
    
    public void PrintSum(ArrayList<DeliveryShop> shop){
        System.out.printf("%15s  >> \n",Thread.currentThread().getName());
        System.out.printf("%15s  >> %s\n",Thread.currentThread().getName(),"=".repeat(52));
        System.out.printf("%15s  >> Summary\n",Thread.currentThread().getName());
        for(int i=0 ; i< shop.size(); i++){
            System.out.printf("%15s  >> %15s  received = %5d, delivered = %5d, success rate = %5.2f \n",
                Thread.currentThread().getName(),shop.get(i),shop.get(i).getSumParcel(),shop.get(i).getSumParcel()-shop.get(i).getParcel(),shop.get(i).success());
        }   
    }
    public static void main(String[] args) {
        String path = "src/main/java/Project2_6613112/";
        String in_name = "config.txt";
        Scanner fileScan = null;
        boolean open_success = true;

        try{
            File file_in = new File(path+in_name);
            Scanner fileInScan = new Scanner(file_in);
            fileScan = fileInScan;
        }
        catch(Exception e){ 
            System.err.println(e);
            open_success = false;
        }
        
        Scanner keyboardScan = new Scanner(System.in);
        while(!open_success){
            File file_con;
            try{
                System.out.println("New File Name: ");
                in_name = keyboardScan.nextLine();
                file_con = new File(path+in_name);
                fileScan = new Scanner(file_con);
                open_success = true;
            }
            catch(Exception e){
                 System.err.println(e);
            }
        }
        int days = 0, bike_num = 0, bike_maxload = 0, truck_num = 0, truck_maxload = 0;
        int seller_num = 0, seller_maxdrop = 0, bike_deli = 0, truck_deli = 0;
        while(fileScan.hasNext()){
            String line = fileScan.nextLine();
            String [] cols = line.split(",");
            for(int i=0; i<cols.length;i++){
                    cols[i] = cols[i].trim();
            }
            switch(cols[0]){
                case "days":
                    days = Integer.parseInt(cols[1]);
                    break;
                case "bike_num_maxload":
                    bike_num = Integer.parseInt(cols[1]);
                    bike_maxload = Integer.parseInt(cols[2]);
                    break;
                case "truck_num_maxload":
                    truck_num = Integer.parseInt(cols[1]);
                    truck_maxload = Integer.parseInt(cols[2]);
                    break;
                case "seller_num_maxdrop":
                    seller_num = Integer.parseInt(cols[1]);
                    seller_maxdrop = Integer.parseInt(cols[2]);
                    break;
                case "delivery_bybike_bytruck":
                    bike_deli = Integer.parseInt(cols[1]);
                    truck_deli = Integer.parseInt(cols[2]);
                    break;
            }
        }
        Fleet bikeFleet = new Fleet(bike_num, bike_maxload,"bikes");
        Fleet truckFleet = new Fleet(truck_num, truck_maxload,"trucks");
        
        CyclicBarrier barrier = new CyclicBarrier(seller_num + bike_deli + truck_deli + 1);

        ArrayList<DeliveryShop> shop = new ArrayList<>();
        ArrayList<DeliveryThread> deliveryshop = new ArrayList<>();
        for(int i=0; i < bike_deli; i++){
            DeliveryShop obj = new DeliveryShop("BikerDelivery_"+i);
            deliveryshop.add(new DeliveryThread("BikeDelivery_"+i,obj,bikeFleet,days,barrier));
            shop.add(obj);
        }
        for(int i=0; i < truck_deli; i++){
            DeliveryShop obj = new DeliveryShop("TruckDelivery_"+i);
            deliveryshop.add(new DeliveryThread("TruckDelivery_"+i,obj,truckFleet,days,barrier));
            shop.add(obj);
        }

        ArrayList<SellerThread> seller = new ArrayList<>();
        
        for(int i =0; i < seller_num; i++){
            seller.add(new SellerThread("Seller_"+i,seller_maxdrop,shop,days,barrier));
        }
        NewMain print = new NewMain();
        print.PrintMain(days,bike_num,bike_maxload,truck_num,truck_maxload,seller,seller_maxdrop,deliveryshop);
        
        for(SellerThread sell : seller){sell.start();}
        
        for(DeliveryThread delithread : deliveryshop){delithread.start();}
        
        try{
            for(int i=1; i<=days; i++){
                int x = -1;
                x = barrier.await();
                if(x == 0){
                    System.out.printf("%15s  >> \n",Thread.currentThread().getName());
                    System.out.printf("%15s  >> %s\n",Thread.currentThread().getName(),"=".repeat(52));
                    System.out.printf("%15s  >> Day %d\n",Thread.currentThread().getName(),i);
                }
                barrier.await();
                barrier.await();
                barrier.await();
            }
        }
        catch(Exception e) {}

        for (SellerThread sell : seller) {
            try {sell.join();} 
            catch (InterruptedException e) { }
        }

        for (DeliveryThread delithread : deliveryshop) {
            try {delithread.join();} catch (InterruptedException e) { }
        }
        print.PrintSum(shop);
    }
}
