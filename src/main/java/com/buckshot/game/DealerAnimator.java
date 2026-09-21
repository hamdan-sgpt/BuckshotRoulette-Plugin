package com.buckshot.game;

import com.buckshot.BuckshotRoulette;
import org.bukkit.Location;

public class DealerAnimator {

    private final BuckshotGame game;
    private Location baseLoc;

    public DealerAnimator(BuckshotGame game) {
        this.game = game;
    }

    public void spawnDealer(Location loc) {
        // Dealer dihapus - tidak ada visual yang mengganggu
        this.baseLoc = loc.clone();
    }

    // Empty animations - dealer tidak ada
    public void playGrabGunAnimation(Runnable onComplete) {
        if (onComplete != null) onComplete.run();
    }

    public void playAimAtPlayerAnimation(Runnable onComplete) {
        if (onComplete != null) onComplete.run();
    }

    public void playAimAtSelfAnimation(Runnable onComplete) {
        if (onComplete != null) onComplete.run();
    }

    public void playDeathAnimation(Runnable onComplete) {
        if (onComplete != null) onComplete.run();
    }

    public void removeDealer() {
        // Tidak ada yang perlu di cleanup
    }

    public Object getGunHolder() {
        return null;
    }

    public boolean isAnimating() {
        return false;
    }

    public Location getBaseLocation() {
        return baseLoc;
    }
}
