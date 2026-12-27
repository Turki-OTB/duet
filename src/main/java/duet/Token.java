package duet;

public class Token {
    public final TokenType type;
    public final int line;
    public final String text;

    public Token(TokenType type, String text, int line){
        this.type = type;
        this.line = line;
        this.text = text;
    }
    @Override
    public String toString(){
        return this.type + " " + this.text + " " + this.line;
    }
}
