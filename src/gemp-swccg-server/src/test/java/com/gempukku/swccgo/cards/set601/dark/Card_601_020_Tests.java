package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Mercenary Slavers */
public class Card_601_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rifle", "1_153"); // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("card", "601_20"); // Mercenary Slavers
                    put("xizor", "10_45"); // Prince Xizor
                    put("trooper", "1_194"); // Stormtrooper
                    put("ship", "1_306"); // Vader's Custom TIE
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MercenarySlaversStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Mercenary Slavers", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_7);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void MercenarySlaversDeploysOnSiteUnlessReflectionsTwoObjectiveOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("card")));
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void MercenarySlaversMakesOwnGangsterSlaverWithForfeitPlusTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("xizor"), scn.GetDSCard("trooper"));
        int forfeit = scn.GetForfeit(scn.GetDSCard("xizor"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().hasKeyword(scn.gameState(), scn.GetDSCard("xizor"), Keyword.SLAVER));
        assertFalse(scn.game().getModifiersQuerying().hasKeyword(scn.gameState(), scn.GetDSCard("trooper"), Keyword.SLAVER));
        assertEquals(forfeit + 2, scn.GetForfeit(scn.GetDSCard("xizor")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
    }

    /** Luke has fired a Blaster Rifle (destiny +1) at Xizor (defense value 3), drawing 3. */
    private VirtualTableScenario GetFired(boolean slavers) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("xizor"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        if (slavers) scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(2);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("xizor"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MercenarySlaversReducesWeaponDestinyTargetingSlavers() {
        var scn = GetFired(true);
        assertFalse(scn.GetDSCard("xizor").isHit());
    }

    @Test
    public void MercenarySlaversBlasterRifleHitsXizorWithoutThisEffect() {
        var scn = GetFired(false);
        assertTrue(scn.GetDSCard("xizor").isHit());
    }
}
