// This file is part of www.nand2tetris.org
// and the book "The Elements of Computing Systems"
// by Nisan and Schocken, MIT Press.
// File name: projects/04/Fill.asm

// Runs an infinite loop that listens to the keyboard input.
// When a key is pressed (any key), the program blackens the screen
// by writing 'black' in every pixel;
// the screen should remain fully black as long as the key is pressed. 
// When no key is pressed, the program clears the screen by writing
// 'white' in every pixel;
// the screen should remain fully clear as long as no key is pressed.

//// Replace this comment with your code.


// if (Keyboard == 0)
//    keep the screen white
// else
//       black it out


(START)

// check if Keyboard == 0
@24576
D = A
@BLACK
D;JNE   // if Keyboard != 0 goto BLACK

@START
0;JMP   // goto begining and check the keyboard

// black out the screen
(BLACK)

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
@RESET
D;JGT   // if i > n goto END

@addr
A = M   // A holds the address of M (16384)
M = -1  // assigns -1 to the address A holds currently

@i
M = M + 1   // i = i + 1


@LOOP
0;JMP   // goto (LOOP)

(RESET)
@START
0;JMP   // goto START and check the Keyboard