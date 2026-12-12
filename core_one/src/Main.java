
/**
 *creates the canonical smaller k-mer lexicographical from string and revesed compliment as long
 * @param SeqPiece
 * @return
 */
public long findCanonicalK_mers(String SeqPiece) {
    StringBuilder compliment = new StringBuilder();

    for (int i = 0, n = SeqPiece.length(); i < n; i++) {
        if (SeqPiece.charAt(i) == 'A') {
            compliment = compliment.append("T");
        }
        else if (SeqPiece.charAt(i) == 'T') {
            compliment = compliment.append("A");
        }
        else if (SeqPiece.charAt(i) == 'C') {
            compliment = compliment.append("G");
        }
        else if (SeqPiece.charAt(i) == 'G') {
            compliment = compliment.append("C");
        }
    }
    String reversedCompliment = compliment.reverse().toString();



    long encodedKmer = 0;
    return encodedKmer;
}



void main() {
    //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
    // to see how IntelliJ IDEA suggests fixing it.
    IO.println(String.format("Hello and welcome!"));

    for (int i = 1; i <= 5; i++) {
        //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
        // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
        IO.println("i = " + i);
    }
}
