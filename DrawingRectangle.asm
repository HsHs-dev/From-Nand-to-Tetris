// program: draw a rectangel 16 bits wide and R0 pixels long

@SCREEN
D = A
@addr
M = D   // addr = 16384

@R0
D = M
@n
M = D   // n = RAM[0]

@i
M = 0   // i = 0

(LOOP)
@i
D = M
@n
D = D - M
@END
D;JGT   // if i > n goto END

@addr
A = M   // A holds the address of M (16384)
M = -1  // assigns -1 to the address A holds currently

@i
M = M + 1   // i = i + 1

@32
D = A
@addr
M = M + D   // addr = addr + 32 (jump to the next line)

@LOOP
0;JMP   // goto (LOOP)

(END)
@END    // program's END
0;JMP   // infinite loop