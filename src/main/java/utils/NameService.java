package utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NameService {

    //removes illegal characters from sample ids
    public static String makeSampleLabelValid(String identifier){
        return identifier.replaceAll("[\\[\\](),]", "");
    }

    public static String generateLabel(String node1, String node2) {
        return "(" + node1 + "," + node2 + ")";
    }

    public static List<String> decodeTopLevelOfLabel(String label){
        int bracketCounter = 0;
        for(int i = 0; i < label.length(); i++){
            if(label.charAt(i) == '('){
                bracketCounter++;
                continue;
            }
            if(label.charAt(i) == ')'){
                bracketCounter--;
                continue;
            }
            if(bracketCounter == 1 && label.charAt(i) == ','){
                List<String> result = new ArrayList<>();
                result.add(label.substring(1, i));
                result.add(label.substring(i+1, label.length()-1));
                return result;
            }
        }
        throw new IllegalArgumentException("Input was not a valid label");
    }

    public static List<String> decodeLabel(String label) {
        return Arrays.stream(label.split("[(),]")).filter(l -> !l.isEmpty()).toList();
    }
}
