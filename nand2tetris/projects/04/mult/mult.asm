// This file is part of www.nand2tetris.org
// and the book "The Elements of Computing Systems"
// by Nisan and Schocken, MIT Press.
// File name: projects/04/Mult.asm

// Multiplies R0 and R1 and stores the result in R2.
// Assumes that R0 >= 0, R1 >= 0, and R0 * R1 < 32768.
// (R0, R1, R2 refer to RAM[0], RAM[1], and RAM[2], respectively.)

//// Replace this comment with your code.


// program: multiplies R0 and R1 and stores the result in R2
// for (int i = 0; i < n; i++) {
//      add R0 to R0
// }

// sum = 0
// n = R1
// i = 0

// LOOP:
//  if i > n goto END
//  sum = sum + RAM[0]
//  i = i + 1
// goto LOOP

// END:
//  goto END

@sum
M = 0   // sum = 0

@R1
D = M
@n
M = D   // n = R1

@i
M = 0   // i = 0

(LOOP)
@i
D = M
@n
D = D - M   // if i >= n goto STOP
@STOP
D;JEQ

@sum
D = M
@R0
D = D + M
@sum
M = D   // sum = sum + RAM[0]
@i
M = M + 1   // i = i + 1
@LOOP
0;JMP

(STOP)
@sum
D = M
@R2
M = D   // RAM[2] = sum

(END)
@END    // END of the program
0;JMP