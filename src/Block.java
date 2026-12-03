import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;

public class Block {
    public String hash;
    public String previousHash;
    private String data;
    private long timeStamp;
    private int nonce;
    private int difficulty;


    public Block(String data, String previousHash)
    {
        this.data = data;
        this.previousHash = previousHash;
        this.timeStamp = new Date().getTime();
        this.hash = calculateHash();
    }//Block

    public Block(String hash, String previousHash, String data, long timeStamp, int nonce, int difficult)
    {
        this.hash = hash;
        this.previousHash = previousHash;
        this.data = data;
        this.timeStamp = timeStamp;
        this.nonce = nonce;
        this.difficulty = difficult;
    }


    public String calculateHash() {
        String input = previousHash + Long.toString(timeStamp) + Integer.toString(nonce) + data;
        try
        {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for(byte b : hashBytes)
            {
                String hex = Integer.toHexString(0xff & b);
                if(hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }//for
            return hexString.toString();
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }//try-catch
    }//calculateHash

    public void mineBlock(int difficulty)
    {
        String target = new String(new char[difficulty]).replace('\0', '0');
        while (!hash.substring(0, difficulty).equals(target))
        {
            nonce++;
            hash = calculateHash();
        }//while
        System.out.println("Block Mined! : " + hash);
    }//mineBlock

    public String toJson()
    {
        return "{\n"
                + "\"hash\": \"" + escapeJson(hash) + "\",\n"
                + " \"previousHash\": \"" + escapeJson(previousHash) + "\",\n"
                + " \"data\": \"" + escapeJson(data) + "\",\n"
                + " \"timeStamp\": " + timeStamp + ",\n"
                + " \"nonce\": " + nonce + ",\n"
                + " \"difficulty\": " + difficulty + "\n"
                + " }";
    }//toJson

    public static Block fromJson(String jsonObject)
    {
        String hash = extractString(jsonObject, "hash");
        String previousHash = extractString(jsonObject, "previousHash");
        String data = extractString(jsonObject, "data");
        long timeStamp = Long.parseLong(extractNumber(jsonObject, "timeStamp"));
        int nonce = Integer.parseInt(extractNumber(jsonObject, "nonce"));
        int difficulty = Integer.parseInt(extractNumber(jsonObject, "difficulty"));
        return new Block(hash, previousHash, data, timeStamp, nonce, difficulty);
    }//fromJson


    private static String escapeJson(String text) {
        return text.replace("\\", "\\\\").replace("\"","\\\"").replace("\n", "\\n");
    }//escapeJson

    private static String unescapeJson(String text) {
        return text.replace("\\n", "\n").replace("\\\"","\"").replace("\\\\", "\\");
    }//unescapeJson


    private static String extractString(String jsonObject, String key) {
        String pattern = "\"" + key + "\": \"";
        int start = jsonObject.indexOf(pattern) + pattern.length();
        int end = start;
        while (end<jsonObject.length())
        {
            if(jsonObject.charAt(end)=='"' && jsonObject.charAt(end-1)!='\\')
                end++;
        }//while
        return unescapeJson(jsonObject.substring(start,end));
    }//extractString

    private static String extractNumber(String jsonObject, String key) {
        String pattern = "\"" + key + "\": \"";
        int start = jsonObject.indexOf(pattern) + pattern.length();
        int end = start;

        while (end<jsonObject.length() && (Character.isDigit(jsonObject.charAt(end)) || jsonObject.charAt(end)=='-'))
            end++;

        return jsonObject.substring(start,end);
    }//extractNumber


    public  String getData(){return data;}
    public void setData(String data) {this.data = data;}
    public int getNonce(){return nonce;}
    public long getTimeStamp(){return timeStamp;}
    public int getDifficulty() { return difficulty; }
}//Block
