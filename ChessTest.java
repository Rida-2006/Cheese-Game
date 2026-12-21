public class ChessTest {
    static long count(Board b,int depth){
        if(depth==0) return 1;
        long total=0;
        for(Move m:b.legalMoves()) total+=count(new Board(b,m),depth-1);
        return total;
    }
    static Board play(String line){
        Board b=new Board();
        for(String token:line.split(" ")){
            Move m=b.legalMoves().stream().filter(x->x.toString().equals(token)).findFirst()
                .orElseThrow(()->new AssertionError(token));
            b=new Board(b,m);
        }
        return b;
    }
    static void require(boolean value){ if(!value) throw new AssertionError(); }
    public static void main(String[] args){
        require(count(new Board(),4)==197281);
        Board mate=play("f2-f3 e7-e5 g2-g4 d8-h4");
        require(mate.check() && mate.legalMoves().isEmpty());
        Board castle=play("e2-e4 e7-e5 g1-f3 b8-c6 f1-c4 g8-f6 e1-g1");
        require(castle.at(61).kind()==Kind.ROOK && castle.at(63)==null);
        Board ep=play("e2-e4 a7-a6 e4-e5 d7-d5 e5-d6");
        require(ep.at(27)==null && ep.at(19).white());
        Board promoted=play("a2-a4 h7-h5 a4-a5 h5-h4 a5-a6 h4-h3 a6-b7 h3-g2 b7-a8=N");
        require(promoted.at(0).kind()==Kind.KNIGHT);
        Board stale=play("e2-e3 a7-a5 d1-h5 a8-a6 h5-a5 h7-h5 a5-c7 a6-h6 h2-h4 f7-f6 c7-d7 e8-f7 d7-b7 d8-d3 b7-b8 d3-h7 b8-c8 f7-g6 c8-e6");
        require(!stale.check() && stale.legalMoves().isEmpty());
        System.out.println("Chess tests passed.");
    }
}
