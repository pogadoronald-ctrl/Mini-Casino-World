import java.util.Scanner;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Random;

public class MiniCasinoWorld {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("How much money do you have?: ");
        int money = Integer.parseInt(scanner.nextLine());

        System.out.println("How many seconds do you want to play?: ");
        int secondsToPlay = Integer.parseInt(scanner.nextLine());

        int[] payoffValues = {0, 1, 5, 100};
        int[] machineA = new int[payoffValues.length];
        int[] machineB = new int[payoffValues.length];

        int totalA;
        int totalB;

        do {
            totalA = 0;
            System.out.println("\nMachine A:");
            System.out.println("Total percentage must equal 100%.\n");

            for (int i = 0; i < payoffValues.length; i++) {
                System.out.print("Pay off of " + payoffValues[i] + ": ");
                System.out.flush();
                machineA[i] = Integer.parseInt(scanner.nextLine());
                totalA += machineA[i];
            }

            if (totalA != 100) {
                System.out.println("Total is " + totalA + "%. It must equal 100%. Try again.");
                Arrays.fill(machineA, 0);
            }

        } while (totalA != 100);

        System.out.println("Machine A percentages accepted.");

        do {
            totalB = 0;
            System.out.println("\nMachine B:");
            System.out.println("Total percentage must equal 100%.\n");
            
            for (int i = 0; i < payoffValues.length; i++) {
                System.out.print("Pay off of " + payoffValues[i] + ": ");
                System.out.flush();
                machineB[i] = Integer.parseInt(scanner.nextLine());
                totalB += machineB[i];
            }
            
            if (totalB != 100){
                System.out.println("Total is " + totalB + "%. It must equal 100%. Try again.");
                Arrays.fill(machineB, 0);
            }
        } while (totalB != 100);
        
        System.out.println("\nThe agent has " + money + " initial money with " + secondsToPlay + " seconds of play time");
        
        ArrayList<Double> machineAResults = new ArrayList<>();
        ArrayList<Double> machineBResults = new ArrayList<>();
        Random rand = new Random();
        int[] chosenMachine;
        
        //Machine Selection
        int round = 1;
        while (secondsToPlay > 9 && money > 0) {
            secondsToPlay -= 10;
            money -= 1;
            System.out.println("\nRound: " + round);
            
            System.out.println("The agent has " + money + " money remaining and " + secondsToPlay + " seconds left to play");           
            
            System.out.println("\nPrevious Results of Machine A are: " + machineAResults);
            System.out.println("Previous Results of Machine B are: " + machineBResults);

            double meanA = Mean.calculate(machineAResults);
            double meanB = Mean.calculate(machineBResults);
            double varianceA = Variance.calculate(machineAResults, meanA);
            double varianceB = Variance.calculate(machineBResults, meanB);
            double stdDevA = Math.sqrt(varianceA);
            double stdDevB = Math.sqrt(varianceB);

            System.out.println("\nAccording to previous rounds, \nMachine A has an average payoff of " + meanA + " with a standard deviation of " +stdDevA
                                + ", while Machine B has an average payoff of " + meanB + " with a standard deviation of " + stdDevB);
            
            double guessA = meanA + stdDevA * rand.nextGaussian();
            double guessB = meanB + stdDevB * rand.nextGaussian();
            
            System.out.println("After evaluating both machines, the agent predicts Machine A could have a profitability estimate of " + guessA +
                                ", while Machine B could have an estimate of " + guessB);
            
            double result;
            String machine;
            if (guessA > guessB){
                chosenMachine = machineA;
                machine = "A";
                result = Play.spin(chosenMachine, payoffValues);
                machineAResults.add(result);
            } else if(guessB > guessA){
                chosenMachine = machineB;
                machine = "B";
                result = Play.spin(chosenMachine, payoffValues);
                machineBResults.add(result);
            }else {
                chosenMachine = rand.nextBoolean() ? machineA:machineB;
                result = Play.spin(chosenMachine, payoffValues);
                if (chosenMachine == machineA){
                    machineAResults.add(result);
                    machine = "A";
                } else {
                    machineBResults.add(result);
                    machine = "B";
                }
            }
            
            money += result;
            
            System.out.println("\nThe agent chose Machine " + machine );
            System.out.println("The slot machine returns " + result);
            System.out.println("The agent has " + money + " money remaining");

            round++;
        }
                      
        System.out.println("\nEnd of Simulation");
        if (secondsToPlay <= 9){
            System.out.println("The agent has run out of time");
        } else if (money <= 0){
            System.out.println("The agent has run out of money");
        }
        
        System.out.println("Final amount of money: " + money);
        System.out.println("Remaining seconds left: " + secondsToPlay);
        
        scanner.close();
    }
    
    public static class Mean {
        public static double calculate(ArrayList<Double> results) {
            if (results.isEmpty()){
                return 0.0;
            }
            double sum = 0.0;
            for (double num : results) {
                sum += num;
            }

            return sum / results.size();
        }
    }
    
    public static class Variance {
        public static double calculate(ArrayList<Double> results, double mean) {

            if (results.size() <= 1) {
                return 0.0;  
            }

            double sumSquaredDiffs = 0.0;

            for (double num : results) {
                double diff = num - mean;
                sumSquaredDiffs += diff * diff;
            }

            return sumSquaredDiffs / (results.size() - 1);
        }
    }
    
    public static class Play {
        public static int spin(int[] chosenMachine, int[] payoffValues){
            Random rand = new Random();
            int result = 1 + rand.nextInt(100);    
            int rangeboundary = 0;
            
            for (int i = 0; i < chosenMachine.length; i++){
                rangeboundary += chosenMachine[i];
                if (result <= rangeboundary){
                    return payoffValues[i];
                }
            }
            
            return payoffValues[payoffValues.length - 1];
        }
    }
}

