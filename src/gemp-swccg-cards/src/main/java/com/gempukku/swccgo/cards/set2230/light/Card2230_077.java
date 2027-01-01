package com.gempukku.swccgo.cards.set2230.light;

import com.gempukku.swccgo.cards.conditions.UndercoverCondition;
import com.gempukku.swccgo.cards.set1230.light.Card1230_077;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import java.time.LocalDate;

/**
 * Set: Virtual Block 3
 * Type: Character
 * Subtype: Rebel
 * Title: Orrimaarko
 * Original version of 1230_77: the Virtual Block 3 release sheet text (Dec 2009, also on the PC card image), later
 * errata'd by AR 2.0 Appendix A / the Virtual Cards Master List, which drop "Unless Undercover,". Anything Goes only
 * (docs/legacy-versions.md).
 */
public class Card2230_077 extends Card1230_077 {
    public Card2230_077() {
        super();
        setGameText("Once per game, may take a rifle and/or an Interrupt with 'scout' in game text into hand from Reserve Deck; reshuffle. Unless Undercover, while alone at an exterior site, opponent's weapon destiny draws here are -2. Immune to attrition < 4.");
        setLegacyVersion(new LegacyVersion("1230_77", "",
                "Virtual Block 3 release sheet (2009-12-07), card #78; superseded by the PC forum errata (2012-07-13)", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 13)));
    }

    /** The release sheet says "Unless Undercover," before the weapon destiny sentence. */
    @Override
    protected Condition weaponDestinyCondition(PhysicalCard self) {
        return new AndCondition(new NotCondition(new UndercoverCondition(self)), super.weaponDestinyCondition(self));
    }
}
