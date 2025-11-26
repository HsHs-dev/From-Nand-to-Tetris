// VM Translator of Virtual Machine Translator is a program
// that takes a VM code and translate it to Assembly code.

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;

public class VMTranslator {

    public static void main(String[] args) {

        // let the user enter the VM file name
        String fileName = args[0];

        File file = new File(fileName);
        // check if it's a regular file
        boolean isFile = file.isFile();

        // check if it's a dirctory
        boolean isDirectory = file.isDirectory();

        // working flow
        if (isFile) {

            // creating a parser object to parse the VM file
            Parser parserObj = new Parser(fileName);
            String parsedFile = parserObj.parsing();

            // translate the parsed file and write to the output file
            String outputFileName = fileName.replaceAll("vm", "asm");
            CodeWriter codeWriterObj = new CodeWriter(parsedFile, outputFileName);
            codeWriterObj.codeWriting();

        } else if (isDirectory) {
            // if it is a directory, open it and read each
            // .vm file and translate it and combine them

            File[] folder = file.listFiles();
            // for each .vm file, create a parser obj and then pass
            // the parsed result for all of them to a codeWriter obj
            String parsedFiles = "";

            for (int i = 0; i < folder.length; i++) {
                String name = folder[i].getName();
                if (name.endsWith(".vm")) {
                    Parser parserObj = new Parser(folder[i] + "");
                    String parsedFile = parserObj.parsing();
                    parsedFiles += parsedFile;
                }
            }

            String outputFileName = fileName + ".asm";
            CodeWriter obj = new CodeWriter(parsedFiles, outputFileName);
            obj.codeWriting();
        }

    }

}

class Parser {

    private String inputFileName;
    private static String lexicalAnalysis = "";

    public Parser(String inputFileName) {
        this.inputFileName = inputFileName;
    }

    public String parsing() {

        // read the input file
        try {

            BufferedReader reader = new BufferedReader(new FileReader(inputFileName));
            String line;

            while ((line = reader.readLine()) != null) {

                // remove beginning whitespaces
                line = removeBeginingWhiteSpaces(line);

                // remove inline comments
                line = removeInlineComments(line);

                // check if the line is empty or a comment
                if (emptyOrComment(line)) {
                    continue;
                }

                // check the type of the command
                if (line.startsWith("push") || line.startsWith("pop")) {
                    // split command to three components
                    String[] components = new String[3];
                    components = line.split("\\s");

                    String comp1 = commandType(components[0]);
                    String comp2 = components[1];
                    String comp3 = components[2];

                    lexicalAnalysis += comp1 + " " + comp2 + " " + comp3 + "\n";

                } else if (line.startsWith("label") || line.startsWith("if")
                        || line.startsWith("goto")) {

                    // split command to two components
                    String[] components = new String[2];
                    components = line.split("\\s");

                    String comp1 = commandType(components[0]);
                    String comp2 = components[1];

                    lexicalAnalysis += comp1 + " " + comp2 + "\n";

                } else if (line.startsWith("call") || line.startsWith("function")
                        || line.startsWith("return")) {

                    if (line.startsWith("return")) {
                        String component = commandType(line);
                        lexicalAnalysis += component + "\n";

                    } else {

                        String[] components = new String[3];
                        components = line.split("\\s");
                        String comp1 = commandType(components[0]);
                        String comp2 = components[1];
                        String comp3 = components[2];

                        lexicalAnalysis += comp1 + " " + comp2 + " " + comp3 + "\n";

                    }

                } else {

                    String[] components = new String[2];
                    components = line.split("\\s");
                    String comp1 = commandType(components[0]);
                    String comp2 = components[0];

                    lexicalAnalysis += comp1 + " " + comp2 + "\n";

                }

            } // end of the while loop

            // close resources
            reader.close();

        } catch (IOException e) {
            e.printStackTrace();
        }

        return lexicalAnalysis;

    }

    public String removeBeginingWhiteSpaces(String line) {
        line = line.strip();
        return line;
    }

    public String removeInlineComments(String line) {
        line = line.replaceAll("//.*", "");
        return line;
    }

    public boolean emptyOrComment(String line) {
        return (line.isEmpty() || line.indexOf("/") == 0);
    }

    public String commandType(String command) {
        String type;
        switch (command) {
            case ("push"):
                type = "C_PUSH";
                break;

            case ("pop"):
                type = "C_POP";
                break;

            case ("add"):
                type = "C_ARITHMETIC";
                break;

            case ("sub"):
                type = "C_ARITHMETIC";
                break;

            case ("neg"):
                type = "C_ARITHMETIC";
                break;

            case ("eq"):
                type = "C_ARITHMETIC";
                break;

            case ("gt"):
                type = "C_ARITHMETIC";
                break;

            case ("lt"):
                type = "C_ARITHMETIC";
                break;

            case ("and"):
                type = "C_ARITHMETIC";
                break;

            case ("or"):
                type = "C_ARITHMETIC";
                break;

            case ("not"):
                type = "C_ARITHMETIC";
                break;

            case ("label"):
                type = "C_LABEL";
                break;

            case ("if-goto"):
                type = "C_IF";
                break;

            case ("goto"):
                type = "C_GOTO";
                break;

            case ("function"):
                type = "C_FUNCTION";
                break;

            case ("call"):
                type = "C_CALL";
                break;

            case ("return"):
                type = "C_RETURN";
                break;

            default:
                type = "";

        }

        return type;
    }

} // end of Parser class

class CodeWriter {

    private String parsedFile;
    private String outputFileName;

    public CodeWriter(String parsedFile, String outputFileName) {
        this.parsedFile = parsedFile;
        this.outputFileName = outputFileName;

    }

    public void codeWriting() {

        try {

            BufferedReader reader = new BufferedReader(new StringReader(parsedFile));
            BufferedWriter writer = new BufferedWriter(new FileWriter(outputFileName));

            String line;
            while ((line = reader.readLine()) != null) {

                if (line.startsWith("C_PUSH") || line.startsWith("C_POP")) {

                    String command = writePushPop(line);
                    writer.write(command);

                } else if (line.startsWith("C_LABEL") || line.startsWith("C_GOTO")
                        || line.startsWith("C_IF")) {

                    String command = writeCond(line);
                    writer.write(command);

                } else if (line.startsWith("C_CALL") || line.startsWith("C_FUNCTION")
                        || line.startsWith("C_RETURN")) {

                    String command = writeFun(line);
                    writer.write(command);

                } else {

                    String[] components = line.split("\\s");
                    String command = writeArithmetic(components[1]);
                    writer.write(command);

                }
            }

            // writer.write("(END)\n" + "@END\n" + "0;JMP");

            // close reources
            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public String writePushPop(String line) {

        String[] components = line.split("\\s");

        String constantPush = "@" + components[2] + "\n" +
                "D=A\n" +
                "@SP\n" +
                "A=M\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M+1\n";

        String segmentAbrv = getSegAbrv(components[1]);

        String LCLtoTHATpush = "@" + components[2] + "\n" +
                "D=A\n" +
                "@" + segmentAbrv + "\n" +
                "D=D+M\n" +
                "@addr\n" +
                "M=D\n" +
                "@addr\n" +
                "A=M\n" +
                "D=M\n" +
                "@SP\n" +
                "A=M\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M+1\n";

        String LCLtoTHATpop = "@" + components[2] + "\n" +
                "D=A\n" +
                "@" + segmentAbrv + "\n" +
                "D=D+M\n" +
                "@addr\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M-1\n" +
                "@SP\n" +
                "A=M\n" +
                "D=M\n" +
                "@addr\n" +
                "A=M\n" +
                "M=D\n";

        String staticPush = "@16\n" +
                "D=A\n" +
                "@" + components[2] + "\n" +
                "D=D+A\n" +
                "@R13\n" +
                "M=D\n" +
                "@R13\n" +
                "A=M\n" +
                "D=M\n" +
                "@SP\n" +
                "A=M\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M+1\n";

        String staticPop = "@16\n" +
                "D=A\n" +
                "@" + components[2] + "\n" +
                "D=D+A\n" +
                "@R13\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M-1\n" +
                "@SP\n" +
                "A=M\n" +
                "D=M\n" +
                "@R13\n" +
                "A=M\n" +
                "M=D\n";

        String tempPush = "@" + components[2] + "\n" +
                "D=A\n" +
                "@5\n" +
                "D=D+A\n" +
                "@addr\n" +
                "M=D\n" +
                "@addr\n" +
                "A=M\n" +
                "D=M\n" +
                "@SP\n" +
                "A=M\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M+1\n";

        String tempPop = "@" + components[2] + "\n" +
                "D=A\n" +
                "@5\n" +
                "D=D+A\n" +
                "@addr\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M-1\n" +
                "@SP\n" +
                "A=M\n" +
                "D=M\n" +
                "@addr\n" +
                "A=M\n" +
                "M=D\n";

        String thisOrThat = zeroOrOne(components[2]);
        String pointerPush = "@" + thisOrThat + "\n" +
                "D=M\n" +
                "@SP\n" +
                "A=M\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M+1\n";

        String pointerPop = "@SP\n" +
                "M=M-1\n" +
                "@SP\n" +
                "A=M\n" +
                "D=M\n" +
                "@" + thisOrThat + "\n" +
                "M=D\n";

        switch (components[1]) {

            case ("constant"):
                return constantPush;

            case ("local"):
                if (components[0].equals("C_PUSH"))
                    return LCLtoTHATpush;
                else
                    return LCLtoTHATpop;

            case ("argument"):
                if (components[0].equals("C_PUSH"))
                    return LCLtoTHATpush;
                else
                    return LCLtoTHATpop;

            case ("this"):
                if (components[0].equals("C_PUSH"))
                    return LCLtoTHATpush;
                else
                    return LCLtoTHATpop;

            case ("that"):
                if (components[0].equals("C_PUSH"))
                    return LCLtoTHATpush;
                else
                    return LCLtoTHATpop;

            case ("static"):
                if (components[0].equals("C_PUSH"))
                    return staticPush;
                else
                    return staticPop;

            case ("temp"):
                if (components[0].equals("C_PUSH"))
                    return tempPush;
                else
                    return tempPop;

            case ("pointer"):
                if (components[0].equals("C_PUSH"))
                    return pointerPush;
                else
                    return pointerPop;

        }

        return "";
    }

    public String getSegAbrv(String segment) {
        String abrv;

        switch (segment) {
            case ("local"):
                abrv = "LCL";
                break;

            case ("argument"):
                abrv = "ARG";
                break;

            case ("this"):
                abrv = "THIS";
                break;

            case ("that"):
                abrv = "THAT";
                break;

            default:
                abrv = "";
        }
        return abrv;
    }

    public String zeroOrOne(String digit) {
        if (digit.equals("0"))
            return "THIS";
        else
            return "THAT";
    }

    public String writeArithmetic(String cmd) {

        String add = "@SP\n" +
                "AM=M-1\n" +
                "D=M\n" +
                "A=A-1\n" +
                "M=D+M\n";

        String sub = "@SP\n" +
                "AM=M-1\n" +
                "D=M\n" +
                "A=A-1\n" +
                "M=M-D\n";

        String neg = "@SP\n" +
                "A=M\n" +
                "A=A-1\n" +
                "M=-M\n";

        String eq = "@SP\n" +
                "AM=M-1\n" +
                "D=M\n" +
                "@SP\n" +
                "AM=M-1\n" +
                "D=M-D\n" +
                "@labelTrue\n" +
                "D;JEQ\n" +
                "D=0\n" +
                "@labelFalse\n" +
                "0;JMP\n" +
                "(labelTrue)\n" +
                "D=-1\n" +
                "(labelFalse)\n" +
                "@SP\n" +
                "A=M\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M+1\n";

        String gt = "@SP\n" +
                "AM=M-1\n" +
                "D=M\n" +
                "@SP\n" +
                "AM=M-1\n" +
                "D=M-D\n" +
                "@labelTrue\n" +
                "D;JGT\n" +
                "D=0\n" +
                "@labelFalse\n" +
                "0;JMP\n" +
                "(labelTrue)\n" +
                "D=-1\n" +
                "(labelFalse)\n" +
                "@SP\n" +
                "A=M\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M+1\n";

        String lt = "@SP\n" +
                "AM=M-1\n" +
                "D=M\n" +
                "@SP\n" +
                "AM=M-1\n" +
                "D=M-D\n" +
                "@labelTrue\n" +
                "D;JLT\n" +
                "D=0\n" +
                "@labelFalse\n" +
                "0;JMP\n" +
                "(labelTrue)\n" +
                "D=-1\n" +
                "(labelFalse)\n" +
                "@SP\n" +
                "A=M\n" +
                "M=D\n" +
                "@SP\n" +
                "M=M+1\n";

        String and = "@SP\n" +
                "AM=M-1\n" +
                "D=M\n" +
                "A=A-1\n" +
                "M=M&D\n";

        String or = "@SP\n" +
                "AM=M-1\n" +
                "D=M\n" +
                "A=A-1\n" +
                "M=M|D\n";

        String not = "@SP\n" +
                "A=M\n" +
                "A=A-1\n" +
                "M=!M\n";

        switch (cmd) {

            case ("add"):
                return add;

            case ("sub"):
                return sub;

            case ("neg"):
                return neg;

            case ("eq"):
                return eq;

            case ("gt"):
                return gt;

            case ("lt"):
                return lt;

            case ("and"):
                return and;

            case ("or"):
                return or;

            case ("not"):
                return not;

            default:
                return "";
        }

    }

    public String writeCond(String cmd) {

        String[] components = cmd.split("\\s");

        String label = "(" + components[1] + ")\n";

        String GOTO = "@" + components[1] + "\n" +
                "0;JMP\n";

        String ifGoto = "@SP\n" +
                "AM=M-1\n" +
                "D=M\n" +
                "@" + components[1] + "\n" +
                "D;JNE\n";

        switch (components[0]) {
            case ("C_LABEL"):
                return label;
            case ("C_GOTO"):
                return GOTO;
            case ("C_IF"):
                return ifGoto;
            default:
                return "";
        }

    }

    public String writeFun(String line) {

        String returnComd = "@LCL\n" +
                "D=M\n" +
                "@R13\n" +
                "M=D\n" +
                "@R13\n" +
                "D=M\n" +
                "@5\n" +
                "A=D-A\n" +
                "D=M\n" +
                "@R14\n" +
                "M=D\n" +
                "@SP\n" +
                "AM=M-1\n" +
                "D=M\n" +
                "@ARG\n" +
                "M=D\n" +
                "@ARG\n" +
                "D=M+1\n" +
                "@SP\n" +
                "M=D\n" +
                "@R13\n" +
                "D=M\n" +
                "@1\n" +
                "A=D-A\n" +
                "D=M\n" +
                "@THAT\n" +
                "M=D\n" +
                "@R13\n" +
                "D=M\n" +
                "@2\n" +
                "A=D-A\n" +
                "D=M\n" +
                "@THIS\n" +
                "M=D\n" +
                "@R13\n" +
                "D=M\n" +
                "@3\n" +
                "A=D-A\n" +
                "D=M\n" +
                "@ARG\n" +
                "M=D\n" +
                "@R13\n" +
                "D=M\n" +
                "@4\n" +
                "A=D-A\n" +
                "D=M\n" +
                "@LCL\n" +
                "M=D\n" +
                "@R14\n" +
                "A=M\n" +
                "0;JMP\n";

        if (line.equals("C_RETURN"))
            return returnComd;

        String[] components = line.split("\\s");

        String call = "@" + components[1] + "$ret" + "\n" +
                "D=A\n" +
                "@SP\n" +
                "AM=M+1\n" +
                "A=A-1\n" +
                "M=D\n" +
                "@LCL\n" +
                "D=M\n" +
                "@SP\n" +
                "AM=M+1\n" +
                "A=A-1\n" +
                "M=D\n" +
                "@ARG\n" +
                "D=M\n" +
                "AM=M+1\n" +
                "A=A-1\n" +
                "M=D\n" +
                "@THIS\n" +
                "D=M\n" +
                "AM=M+1\n" +
                "A=A-1\n" +
                "M=D\n" +
                "@THAT\n" +
                "D=M\n" +
                "AM=M+1\n" +
                "A=A-1\n" +
                "M=D\n" +
                "@" + components[2] + "\n" +
                "D=A\n" +
                "@nArg\n" +
                "M=D\n" +
                "@SP\n" +
                "D=M\n" +
                "@5\n" +
                "D=D-A\n" +
                "@nArg\n" +
                "D=D-A\n" +
                "@ARG\n" +
                "M=D\n" +
                "@SP\n" +
                "D=M\n" +
                "@LCL\n" +
                "M=D\n" +
                "@" + components[1] + "\n" +
                "0;JMP\n" +
                "(" + components[1] + "$ret" + ")\n";

        String function = "(" + components[1] + ")\n";
        for (int i = 0; i < Integer.parseInt(components[2]); i++)
            function += "@SP\nAM=M+1\nA=A-1\nM=0\n";

        switch (components[0]) {
            case ("C_CALL"):
                return call;

            case ("C_FUNCTION"):
                return function;

            case ("C_RETURN"):
                return returnComd;

            default:
                return "";
        }
    }
}
