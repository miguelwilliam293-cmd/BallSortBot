package com.ballsort.bot;
public class SolverSmoke {
 public static void main(String[] args) {
  for(boolean group:new boolean[]{false,true}){
   String[] s={"AAAC","CCCA","VVVV","LLLL","RRRR","PPPP","",""};
   for(int[] m:Solver.solve(s,group)){
    int max=Solver.maxMove(s,m[0],m[1]);if(max<1)throw new AssertionError("Illegal move");
    s=Solver.move(s,m[0],m[1],group?max:1);
   }
   if(!Solver.done(s))throw new AssertionError("Not solved");
  }
  System.out.println("Solver smoke tests passed");
 }
}
