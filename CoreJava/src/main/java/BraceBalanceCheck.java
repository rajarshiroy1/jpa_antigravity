import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.DelayQueue;

public class BraceBalanceCheck {

    public static void main(String[] args){
        String expr = "{new String } {if tis is true ; then {{ call me } } } ";

        char[] charsArr = expr.toCharArray();

        System.out.println(charsArr);

        Deque<Character> deq= new ArrayDeque<>();

        boolean balanced = true;

        for(char element:charsArr){
            if('{'==element){
                 deq.push(element);

            }else if('}'==element){
                if(deq.size()>0) {
                    deq.pop();
                }else{
                    System.out.println("Brace unbalanced ");
                    balanced= false;
                    break;
                }
            }
        }
        if(deq.size()==0 && balanced ==true ){
            System.out.println("The expression is balanced with braces");
        }else{
            System.out.println("Braces not balanced ");
        }
    }
}
