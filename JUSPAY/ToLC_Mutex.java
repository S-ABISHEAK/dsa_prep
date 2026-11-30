import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class ToLC_Mutex {
    
    // declare all the global scoped variables first using static method

    static int m ;
    static List<String> nodes = new ArrayList<>();
    static Map<String, Integer> indexMap = new HashMap<>();
    static Map<String , Integer> lockedBy = new HashMap<>();

    // Declare the mutex using Reenterant locks : 

    static final ReentrantLock mutex = new ReentrantLock();

    // decare static methods to use the global static variables and work with them

    static Boolean hasLockedAncestors(int index){

        // Before using the formula always check if index is valid
        
        while(index > 0){
            index = (index - 1)/m;
            
            // lockedBy needs string so get it using the index calculated
            
            String parent = nodes.get(index);
            if(lockedBy.containsKey(parent)){
                return true; // parent locked
            }
        }
        return false; // parent not locked
    }


    static List<String> getLockedDescendents(int index){

        // need to consider multiple levels of decendents till the root so use extra variables
        List<String> descendents = new ArrayList<>();
        Queue<Integer> queue = new ArrayDeque<>();

        queue.add(index);

        while(!queue.isEmpty()){

            int parentIndex = queue.poll();

            // Do all the calculations in the index value itself no need of strings

            int firstChild = (parentIndex * m) + 1;
            for(int j = 0 ; j < m ; j++){
                int childIndex = firstChild + j;

                if(childIndex >= nodes.size()){
                    break;
                }

                // get the string name and add it to the list

                String childname = nodes.get(childIndex);

                // Check if locked else leave it

                if(lockedBy.containsKey(childname)){
                    descendents.add(childname);
                }
                queue.add(childIndex);
            }
        }
        return descendents;
    }

    // use the try catch blocks with mutex.lock() before the try block and the mutex.unlock() inside the final block
    static boolean lock(String name, int uid){

        mutex.lock();
        try{
        // get the index of name for checks
        Integer index = indexMap.get(name);

        if(index == null){  // index has to be an Object type not base int
            return false;
        }

        // should be unlocked
        if(lockedBy.containsKey(name)){
            return false;
        }

        if(hasLockedAncestors(index)){
            return false;
        }

        if(!getLockedDescendents(index).isEmpty()){
            return false;
        }

        lockedBy.put(name,uid);

        return true;
        }finally{
            mutex.unlock();
        }
    }


    static boolean unlock(String name, int uid){

        mutex.lock();

        try{
        // just check if the uid matches the id with which it is locked
        if(!Objects.equals(lockedBy.get(name), uid)){
            return false;
        }

        lockedBy.remove(name);

        return true;
        }finally{
            mutex.unlock();
        }
    }


    static boolean upgrade(String name, int uid){

        mutex.lock();

        try{
        // index related checks needs the index of name

        Integer index = indexMap.get(name);

        if(index == null){
            return false;
        }

        // node should be unlocked
        if(lockedBy.containsKey(name)){
            return false;
        }

        // Ancestors should be unlocked

        if(hasLockedAncestors(index)){
            return false;
        }

        // get the list of descendents with same id lockage

        List<String> descendents = getLockedDescendents(index);

        // Atleast one should be locked
        if(descendents.isEmpty()){
            return false;
        }

        //  locked descendents should be of same id
        for(String child : descendents){
            if(!Objects.equals(lockedBy.get(child), uid)){
                return false;
            }
        }

        for(String child : descendents){
            lockedBy.remove(child);
        }
        lockedBy.put(name, uid);

        return true;
        }finally{
            mutex.unlock();
        }
        
    }
    public static void main(String[] args) throws InterruptedException {
        int n = 7;
        m = 2;

        nodes = Arrays.asList(
                "World",
                "Asia",
                "Africa",
                "China",
                "India",
                "SouthAfrica",
                "Egypt"
        );

        for (int i = 0; i < n; i++) {
            indexMap.put(nodes.get(i), i);
        }

        // Two threads attempting conflicting locks
        Thread t1 = new Thread(() -> {
            System.out.println(
                "Thread 1 - Lock China: " + lock("China", 9)
            );
        });

        Thread t2 = new Thread(() -> {
            System.out.println(
                "Thread 2 - Lock Asia: " + lock("Asia", 10)
            );
        });

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("Final locks: " + lockedBy);
        }
    }


/*
 * LIMITATIONS:
 * 1. Only one thread can modify the tree at a time.
 * 2. Independent branches still cannot run concurrently.
 * 3. Slow operations block other threads.
 * 4. Forgetting unlock() can cause permanent blocking.
 * 5. Fair locking can reduce throughput.
 */