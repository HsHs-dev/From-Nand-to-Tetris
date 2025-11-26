// StackTest.asm

// Initialize SP (stack pointer) to 256
@256
D=A
@SP
M=D

// Push constant 17
@17
D=A
@SP
A=M
M=D
@SP
M=M+1

// Push constant 17
@17
D=A
@SP
A=M
M=D
@SP
M=M+1

// EQ (equal)
@SP
AM=M-1
D=M
A=A-1
D=M-D
@EQ_TRUE_1
D;JEQ
@SP
A=M-1
M=0
@CONTINUE_1
0;JMP
(EQ_TRUE_1)
@SP
A=M-1
M=-1
(CONTINUE_1)

// Push constant 17
@17
D=A
@SP
A=M
M=D
@SP
M=M+1

// Push constant 16
@16
D=A
@SP
A=M
M=D
@SP
M=M+1

// EQ (equal)
@SP
AM=M-1
D=M
A=A-1
D=M-D
@EQ_TRUE_2
D;JEQ
@SP
A=M-1
M=0
@CONTINUE_2
0;JMP
(EQ_TRUE_2)
@SP
A=M-1
M=-1
(CONTINUE_2)

// Push constant 16
@16
D=A
@SP
A=M
M=D
@SP
M=M+1

// Push constant 17
@17
D=A
@SP
A=M
M=D
@SP
M=M+1

// EQ (equal)
@SP
AM=M-1
D=M
A=A-1
D=M-D
@EQ_TRUE_3
D;JEQ
@SP
A=M-1
M=0
@CONTINUE_3
0;JMP
(EQ_TRUE_3)
@SP
A=M-1
M=-1
(CONTINUE_3)

// ... (continue with the rest of your code)

