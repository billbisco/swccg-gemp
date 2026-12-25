package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_087_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_87");
                    put("bwing", "9_66");
                    put("awing", "9_62");
                    put("transport", "3_65");
                    put("falcon", "1_143");
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("isd", "1_302");
                }},
                60, 60,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ConcussionMissilesStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Concussion Missiles", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MISSILE);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void ConcussionMissilesDeploysForOneForceOnBomberAWingFreighterOrTransportOnly() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var bwing = scn.GetLSCard("bwing");
        var awing = scn.GetLSCard("awing");
        var transport = scn.GetLSCard("transport");
        var falcon = scn.GetLSCard("falcon");
        var xwing = scn.GetLSCard("xwing");
        var han = scn.GetLSCard("han");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, bwing, awing, transport, falcon, xwing);
        scn.BoardAsPilot(falcon, han);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoicesAvailable(bwing, awing, transport, falcon));
        assertFalse(scn.LSHasCardChoiceAvailable(xwing));
        scn.LSChooseCard(bwing);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bwing, card));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    private void fireAt(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        var kessel = scn.GetLSCard("kessel");
        var bwing = scn.GetLSCard("bwing");
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, bwing, target);
        scn.AttachCardsTo(bwing, card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(kessel);
        scn.PassBattleStartResponses();
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(card, "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void ConcussionMissilesHitsAStarfighterForFreeWhenDestinyPlusOneIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");

        fireAt(scn, tie, 3); //maneuver 3
        assertTrue(tie.isHit());
    }

    @Test
    public void ConcussionMissilesMissesAStarfighterWhenDestinyPlusOneOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");

        fireAt(scn, tie, 2);
        assertFalse(tie.isHit());
    }

    @Test
    public void ConcussionMissilesAddsNothingAgainstACapitalStarship() {
        var scn = GetScenario();
        var isd = scn.GetDSCard("isd");

        fireAt(scn, isd, 6); //armor 6
        assertFalse(isd.isHit());
    }

    @Test
    public void ConcussionMissilesHitsACapitalStarshipWhenDestinyIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var isd = scn.GetDSCard("isd");

        fireAt(scn, isd, 7);
        assertTrue(isd.isHit());
    }
}
