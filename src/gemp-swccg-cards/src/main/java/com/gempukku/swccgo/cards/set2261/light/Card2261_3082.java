package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.cards.set1261.light.Card1261_082;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 6.1
 * Type: Effect
 * Title: Maneuvering Flaps & Nick Of Time
 * Preview of 1261_82: the Players Committee posted its text on 2009-05-30 (Virtual Set 18 preview set).
 * The release sheet adds "May not be suspended."
 * The preview is known as text only; no picture of it survives. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2261_3082 extends Card1261_082 {
    public Card2261_3082() {
        super();
        setGameText("Deploy on table. Your vehicles with a pilot character or gunner aboard are not hit when 'thrown.' During your deploy phase, may reveal an unpiloted combat vehicle from hand to ▲ its matching pilot character (or vice versa) and deploy both simultaneously. Whenever you play Desperate Tactics, Lucky Shot, On Target, Rapid Fire, or Steady Aim, may draw top card from Reserve Deck. (Immune to Alter.)");
        setLegacyVersion(new LegacyVersion("1261_82", "Preview",
                "PC preview of Virtual Set 18 (text posted 2009-05-30)", LocalDate.of(2009, 5, 30), LocalDate.of(2009, 9, 4)));
    }

    @Override
    protected boolean mayNotBeSuspended() {
        return false;
    }
}
