package auction.domain;

import java.util.Random;

public class ComputerBidder {
    private BiddingStrategy strategy;
    private final int budget;
    private final int estimate;
    private boolean switched;
    public ComputerBidder(BiddingStrategy strategy, int budget, ItemClues clues, Random random) {
        if (strategy == null || budget < 0 || clues == null || random == null) {
            throw new IllegalArgumentException("Invalid computer bidder.");
        }
        this.strategy = strategy;
        this.budget = budget;
        int estimatePercent = 80 + random.nextInt(41);
        estimate = clues.guideValue() * estimatePercent / 100;
    }
    public void setStrategy(BiddingStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Strategy is required.");
        this.strategy = strategy;
    }
    public int decideBid(int minimumBid) {
        // Switch once when bidding would commit more than 40% of the round budget.
        if (!switched && minimumBid > budget * 40 / 100) {
            setStrategy(new CautiousStrategy());
            switched = true;
        }
        return strategy.decideBid(minimumBid, estimate, budget);
    }
    public boolean hasSwitched() { return switched; }
}
