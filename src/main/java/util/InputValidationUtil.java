package util;
import java.util.Scanner;
public class InputValidationUtil {
    public static int validIntInput(Scanner input){
        if(input.hasNextInt()){
            int inputInt = input.nextInt();
            input.nextLine();
            return inputInt;
        }
        else{
            input.nextLine();
            return -1;
        }
    }
    public static double validDoubleInput(Scanner input){
        if(input.hasNextDouble()){
            double inputInt = input.nextDouble();
            input.nextLine();
            return inputInt;
        }
        else{
            input.nextLine();
            return -1;
        }
    }
}
