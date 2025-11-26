import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class HackAssembler {

    public static void main(String[] args) {

        // take the file name from the user,
        // either a file in the same directory or the absolute path of the file

        String fileName = "Pong.asm";

        // remove whitespaces, comments,e and empty lines
        // and produce an assembly only text file
        String cleanedOutFileName = "cleaned" + fileName;
        Cleaner cleanerObject = new Cleaner(fileName, cleanedOutFileName);
        cleanerObject.remover();

        // creating the symbol table
        String symbolTableOut = "cleanedWithSymbols.asm";
        SymbolTable symbolObject = new SymbolTable(cleanedOutFileName, symbolTableOut);
        symbolObject.tokenize();

        // read the cleaned file and produce binary e.g. .hack file
        String parserOutFileName = fileName.replaceAll("asm", "hack");
        Parser parserObject = new Parser(symbolTableOut, parserOutFileName);
        parserObject.parse();

    }

}

class Parser {

    private String[][] comp = {
            { "0", "0101010" },
            { "1", "0111111" },
            { "-1", "0111010" },
            { "D", "0001100" },
            { "A", "0110000" },
            { "M", "1110000" },
            { "!D", "0001101" },
            { "!A", "0110001" },
            { "!M", "1110001" },
            { "-D", "0001111" },
            { "-A", "0110011" },
            { "-M", "1110011" },
            { "D+1", "0011111" },
            { "A+1", "0110111" },
            { "M+1", "1110111" },
            { "D-1", "0001110" },
            { "A-1", "0110010" },
            { "M-1", "1110010" },
            { "D+A", "0000010" },
            { "D+M", "1000010" },
            { "D-A", "0010011" },
            { "D-M", "1010011" },
            { "A-D", "0000111" },
            { "M-D", "1000111" },
            { "D&A", "0000000" },
            { "D&M", "1000000" },
            { "D|A", "0010101" },
            { "D|M", "1010101" }
    };

    private String[][] dest = {
            { "null", "000" },
            { "M", "001" },
            { "D", "010" },
            { "MD", "011" },
            { "A", "100" },
            { "AM", "101" },
            { "AD", "110" },
            { "AMD", "111" }
    };

    private String[][] jump = {
            { "null", "000" },
            { "JGT", "001" },
            { "JEQ", "010" },
            { "JGE", "011" },
            { "JLT", "100" },
            { "JNE", "101" },
            { "JLE", "110" },
            { "JMP", "111" }
    };

    private String inFileName;
    private String outFileName;

    public Parser(String inFileName, String outFileName) {
        this.inFileName = inFileName;
        this.outFileName = outFileName;
    }

    public void parse() {

        try {
            // reading a file
            BufferedReader reader = new BufferedReader(new FileReader(this.inFileName));

            // writing to a file
            BufferedWriter writer = new BufferedWriter(new FileWriter(this.outFileName));

            String line;
            while ((line = reader.readLine()) != null) {

                // if it's an A instruction
                if (line.indexOf("@") == 0) {
                    String address;
                    String binaryAddress;
                    address = line.replaceAll("@", "");
                    binaryAddress = toBinary(address);
                    writer.write(binaryAddress);
                    writer.newLine();
                } else {
                    // split the C instruction parts
                    String[] parts = splitter(line);
                    String dest = lookDest(parts[0]);
                    String comp = lookComp(parts[1]);
                    String jump = lookJump(parts[2]);

                    // combine and write them
                    writer.write("111" + comp + dest + jump);
                    writer.newLine();
                }
            }

            // close resources
            reader.close();
            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static String toBinary(String address) {
        int value = Integer.parseInt(address);
        String result = Integer.toBinaryString(value);
        result = "0" + result;
        while (result.length() != 16) {
            result = "0" + result;
        }
        return result;
    }

    // look up for the corresponding dest code
    public String lookDest(String code) {

        for (int row = 0; row < dest.length; row++) {
            if (dest[row][0].equals(code))
                return dest[row][1];
        }
        return "000";
    }

    // look up for the corresponding comp code
    public String lookComp(String code) {

        for (int row = 0; row < comp.length; row++) {
            if (comp[row][0].equals(code))
                return comp[row][1];
        }
        return "0101010";
    }

    // look up for the corresponding jump code
    public String lookJump(String code) {

        for (int row = 0; row < jump.length; row++) {
            if (jump[row][0].equals(code))
                return jump[row][1];
        }
        return "000";
    }

    // creat an array of C instruction parts
    public static String[] splitter(String code) {
        boolean dest = code.contains("=");
        boolean comp = code.contains("=") || code.contains(";");
        boolean jump = code.contains(";");

        String[] result = new String[3];
        if (dest && comp && jump)
            result = code.split("[=;]");

        if (dest && !jump) {
            result[0] = code.substring(0, code.indexOf("="));
            result[1] = code.substring(code.indexOf("=") + 1);
            result[2] = null;
        }

        if (!dest && jump) {
            result[0] = null;
            result[1] = code.substring(0, code.indexOf(";"));
            result[2] = code.substring(code.indexOf(";") + 1);
        }

        return result;
    }

}

class SymbolTable {

    // initialize the symbol table and fill it with the default given values
    private String[][] symbolTable;
    private String inFileName;
    private String outFileName;

    public SymbolTable(String inFileName, String outFileName) {
        this.inFileName = inFileName;
        this.outFileName = outFileName;
    }

    public void tokenize() {
        // first pass: read the file and add variables to ST
        try {

            symbolTable = initializeST();
            BufferedReader reader = new BufferedReader(new FileReader(this.inFileName));

            String line;
            int lineCounter = 0;
            int address = 23;

            while ((line = reader.readLine()) != null) {
                if (line.indexOf("@") == 0 && Character.isLetter(line.charAt(1))) {
                    String symbol = line.substring(1);
                    String value = lookUp(symbol);
                    if (value == null || value == "") {
                        symbolTable[address][0] = symbol;
                        address++;
                    }
                }

                if (line.indexOf("(") == 0) {
                    String label = line.substring(1, line.indexOf(")"));
                    String value = lookUp(label);
                    if (value == null || value == "") {
                        insert(label, lineCounter);
                    }
                }

                lineCounter++;
            }

            reader.close();

            reader = new BufferedReader(new FileReader(this.inFileName));

            BufferedWriter writer = new BufferedWriter(new FileWriter(this.outFileName));

            while ((line = reader.readLine()) != null) {
                if (line.indexOf("@") == 0 && Character.isLetter(line.charAt(1))) {
                    String command = line.replaceAll("@", "");
                    String value = lookValue(command);
                    writer.write("@" + value);
                    writer.newLine();
                } else if (line.indexOf("(") == 0) {
                    continue;
                } else {
                    writer.write(line);
                    writer.newLine();
                }
            }

            // close resources
            reader.close();
            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public String lookValue(String command) {
        for (int row = 0; row < symbolTable.length; row++) {
            if (symbolTable[row][0] != null && symbolTable[row][0].equals(command)) {
                return symbolTable[row][1];
            }
        }
        return "";
    }

    public void insert(String label, int lineNumber) {
        for (int row = 0; row < symbolTable.length; row++) {
            if (symbolTable[row][0] != null && symbolTable[row][0].equals(label)) {
                symbolTable[row][1] = lineNumber + "";
            }
        }
    }

    public String lookUp(String symbol) {
        for (int row = 0; row < symbolTable.length; row++) {
            if (symbolTable[row][0] == null)
                return "";
            if (symbolTable[row][0].equals(symbol)) {
                return symbolTable[row][1];
            }
        }
        return "";
    }

    public static String[][] initializeST() {

        String[][] symbolTable = new String[50000][2];
        symbolTable[0][0] = "R0";
        symbolTable[0][1] = "0";
        symbolTable[1][0] = "R1";
        symbolTable[1][1] = "1";
        symbolTable[2][0] = "R2";
        symbolTable[2][1] = "2";
        symbolTable[3][0] = "R3";
        symbolTable[3][1] = "3";
        symbolTable[4][0] = "R4";
        symbolTable[4][1] = "4";
        symbolTable[5][0] = "R5";
        symbolTable[5][1] = "5";
        symbolTable[6][0] = "R6";
        symbolTable[6][1] = "6";
        symbolTable[7][0] = "R7";
        symbolTable[7][1] = "7";
        symbolTable[8][0] = "R8";
        symbolTable[8][1] = "8";
        symbolTable[9][0] = "R9";
        symbolTable[9][1] = "9";
        symbolTable[10][0] = "R10";
        symbolTable[10][1] = "10";
        symbolTable[11][0] = "R11";
        symbolTable[11][1] = "11";
        symbolTable[12][0] = "R12";
        symbolTable[12][1] = "12";
        symbolTable[13][0] = "R13";
        symbolTable[13][1] = "13";
        symbolTable[14][0] = "R14";
        symbolTable[14][1] = "14";
        symbolTable[15][0] = "R15";
        symbolTable[15][1] = "15";
        symbolTable[16][0] = "SP";
        symbolTable[16][1] = "0";
        symbolTable[17][0] = "LCL";
        symbolTable[17][1] = "1";
        symbolTable[18][0] = "ARG";
        symbolTable[18][1] = "2";
        symbolTable[19][0] = "THIS";
        symbolTable[19][1] = "3";
        symbolTable[20][0] = "THAT";
        symbolTable[20][1] = "4";
        symbolTable[21][0] = "SCREEN";
        symbolTable[21][1] = "16384";
        symbolTable[22][0] = "KBD";
        symbolTable[22][1] = "24576";

        return symbolTable;
    }

}

class Cleaner {
    private String inFileName;
    private String outFileName;

    public Cleaner(String inFileName, String outFileName) {
        this.inFileName = inFileName;
        this.outFileName = outFileName;
    }

    // remove whitespaces
    public static String removewhitespace(String line) {
        line = line.replaceAll("\\s", "");
        return line;
    }

    // remove comments
    public static String removeComments(String line) {
        line = line.replaceAll("//.*", "");
        return line;
    }

    public void remover() {

        try {
            // read the input file
            BufferedReader reader = new BufferedReader(new FileReader(this.inFileName));

            // creat the output file
            BufferedWriter writer = new BufferedWriter(new FileWriter(this.outFileName));

            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                // remove whitespaces
                String processedLine = removewhitespace(line);

                // remove comments
                processedLine = removeComments(processedLine);

                // remove empty lines
                if (!processedLine.isEmpty()) {
                    if (!isFirstLine) {
                        writer.newLine();
                    } else {
                        isFirstLine = false;
                    }
                    writer.write(processedLine);
                }

            }

            // close sources
            reader.close();
            writer.close();

        } catch (

        IOException e) {
            e.printStackTrace();
        }
    }

}
