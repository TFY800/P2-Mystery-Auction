package auction.domain;

public class AggressiveStrategy implements BiddingStrategy {
    @Override
    public int decideBid(int minimumBid, int estimatedValue, int budget) {
        long strategyLimit = estimatedValue * 11L / 10;
        if (minimumBid <= 0 || minimumBid > budget || minimumBid > strategyLimit) {
            return -1;
        }
        return minimumBid;
    }
}
