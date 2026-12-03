import java.util.ArrayList;

public class Main
{
    public static ArrayList<Block> blockchain = new ArrayList<>();
    public static int difficulty = 4;

    public static void main(String[] args)
    {
        System.out.println("Mining block 1...");
        blockchain.add(new Block("First Block Data", "0"));
        blockchain.get(0).mineBlock(difficulty);

        System.out.println("Mining block 2...");
        blockchain.add(new Block("Second Block Data", blockchain.get(blockchain.size()-1).hash));
        blockchain.get(1).mineBlock(difficulty);


        System.out.println("Mining block 3...");
        blockchain.add(new Block("Third Block Data", blockchain.get(blockchain.size()-1).hash));
        blockchain.get(2).mineBlock(difficulty);

        System.out.println("\nIs Blockchain Valid? : " + isChainValid());
    }

    private static Boolean isChainValid() {
        Block currentBlock;
        Block previousBlock;
        String hashTarget = new String(new char[difficulty]).replace('\0', '0');

        for(int i=1;i<blockchain.size();i++)
        {
            currentBlock = blockchain.get(i);
            previousBlock = blockchain.get(i-1);

            if(!currentBlock.hash.equals(currentBlock.calculateHash()))
            {
                System.out.println("Current Hashes not equal");
                return false;
            }//if

            if(!previousBlock.hash.equals(currentBlock.previousHash))
            {
                System.out.println("Previous Hashes not equal");
                return false;
            }//if

            if(!currentBlock.hash.substring(0, difficulty).equals(hashTarget))
            {
                System.out.println("This block hasn't been mined");
                return false;
            }//if
        }//for i

        return true;
    }//isChainValid
}
