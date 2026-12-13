package auction.domain;

public class AggressiveStrategy implements BiddingStrategy {
    @Override
    public int decideBid(int minimumBid, int estimatedValue, int budget) {
        int strategyLimit = estimatedValue * 110 / 100;
        if (minimumBid <= 0 || minimumBid > budget || minimumBid > strategyLimit) {
            return -1;
        }
        return minimumBid;
    }
}
