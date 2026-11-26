package com.ballsort.bot;
import java.util.*;

final class Solver {
    static final int CAP=4, MAX_STATES=300000;
    static boolean complete(String t) { return t.length()==CAP && t.chars().distinct().count()==1; }
    static boolean done(String[] s) { for(String t:s) if(!t.isEmpty()&&!complete(t))return false; return true; }
    static String key(String[] s){String[] copy=s.clone();Arrays.sort(copy);return String.join("/",copy);}
    static String[] move(String[] s,int i,int j,int n){String[] a=s.clone();int k=a[i].length()-n;a[j]+=a[i].substring(k);a[i]=a[i].substring(0,k);return a;}
    static int maxMove(String[] s,int i,int j){String a=s[i],b=s[j];if(i==j||a.isEmpty()||b.length()==CAP)return 0;char c=a.charAt(a.length()-1);if(!b.isEmpty()&&b.charAt(b.length()-1)!=c)return 0;int n=0;while(n<a.length()&&n<CAP-b.length()&&a.charAt(a.length()-1-n)==c)n++;return n;}
    static int h(String[] s){int n=0;for(String t:s)for(int k=0;k<t.length();k++)if(k==0||t.charAt(k)!=t.charAt(k-1))n++;return n-6;}
    static class Node {String[] s;int g,i,j;Node prev;Node(String[] s,int g,int i,int j,Node p){this.s=s;this.g=g;this.i=i;this.j=j;prev=p;}}
    static List<int[]> solve(String[] initial, boolean group){PriorityQueue<Node> q=new PriorityQueue<>(Comparator.comparingInt((Node n)->n.g+h(n.s)).thenComparingInt(n->-n.g));Map<String,Integer> best=new HashMap<>();q.add(new Node(initial,0,-1,-1,null));best.put(key(initial),0);
      while(!q.isEmpty()){if(Thread.currentThread().isInterrupted())throw new IllegalStateException("Cancelado");Node n=q.poll();if(best.getOrDefault(key(n.s),-1)!=n.g)continue;if(done(n.s)){LinkedList<int[]> path=new LinkedList<>();for(Node p=n;p.prev!=null;p=p.prev)path.addFirst(new int[]{p.i,p.j});return path;}
      for(int i=0;i<n.s.length;i++){String a=n.s[i];if(a.isEmpty()||complete(a))continue;for(int j=0;j<n.s.length;j++){if(maxMove(n.s,i,j)==0)continue;if(n.s[j].isEmpty()&&a.chars().distinct().count()==1)continue;int amount=group?maxMove(n.s,i,j):1;String[] next=move(n.s,i,j,amount);String k=key(next);if(best.getOrDefault(k,Integer.MAX_VALUE)<=n.g+1)continue;best.put(k,n.g+1);q.add(new Node(next,n.g+1,i,j,n));if(best.size()>MAX_STATES)throw new IllegalStateException("Limite de busca");}}}throw new IllegalStateException("Sem solução");}
}
