package com.gempukku.swccgo.cards.set1.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_313o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ywing", "1_147");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("cannon", "1_313o");
                    put("advanced", "1_303");
                    put("tie", "1_304");
                    put("kessel", "1_288");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void BoostedTIECannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cannon").getBlueprint();

        assertEquals("Boosted TIE Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void BoostedTIECannonPrintedUsesOneForceToDeployOnTIEAdvancedX1Only() {
        var scn = GetScenario();
        var cannon = scn.GetDSCard("cannon");
        var advanced = scn.GetDSCard("advanced");
        var tie = scn.GetDSCard("tie");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, advanced, tie);
        scn.MoveCardsToDSHand(cannon);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(cannon);
        assertTrue(scn.DSHasCardChoiceNotAvailable(tie));
        scn.DSChooseCard(advanced);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(advanced, cannon));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    private boolean hits(VirtualTableScenario scn, String ship, int destiny) {
        var cannon = scn.GetDSCard("cannon");
        var advanced = scn.GetDSCard("advanced");
        var kessel = scn.GetDSCard("kessel");
        var target = scn.GetLSCard(ship);

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, advanced, target);
        scn.AttachCardsTo(advanced, cannon);
        scn.DSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, kessel);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return target.isHit();
    }

    @Test
    public void BoostedTIECannonPrintedAddsOneAgainstStarfighter() {
        var scn = GetScenario();
        //Y-wing: maneuver 3
        assertFalse(hits(scn, "ywing", 2));
        assertTrue(hits(GetScenario(), "ywing", 3));
    }

    @Test
    public void BoostedTIECannonPrintedSubtractsOneAgainstCapitalStarship() {
        var scn = GetScenario();
        //Corellian Corvette: armor 4
        assertFalse(hits(scn, "corvette", 5));
        assertTrue(hits(GetScenario(), "corvette", 6));
    }
}
