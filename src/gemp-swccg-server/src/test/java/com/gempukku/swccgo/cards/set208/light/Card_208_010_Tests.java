package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_208_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rkik", "208_10");
                    put("gun", "2_78");
                    put("duneSea", "1_130");
                    put("trooper", "1_28");
                    put("jawa", "12_9");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20, 20,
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
    public void RkikDnecStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rkik").getBlueprint();

        assertEquals("R'kik D'nec, Hero Of The Dune Sea", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_8);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RkikDnecDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var rkik = scn.GetLSCard("rkik");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(rkik);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(rkik);
        assertTrue(scn.LSHasCardChoiceAvailable(dsSite));
        assertTrue(scn.LSHasCardChoiceNotAvailable(lsSite));
    }

    @Test
    public void RkikDnecDeploysJawaIonGunOnRkikForFreeOncePerGame() {
        var scn = GetScenario();
        var rkik = scn.GetLSCard("rkik");
        var gun = scn.GetLSCard("gun");
        var jawa = scn.GetLSCard("jawa");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, rkik, jawa);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(gun);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(rkik, "Deploy Jawa Ion Gun");
        scn.PassAllResponses();
        scn.LSChooseCard(gun);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(rkik, gun));
        assertEquals(force, scn.GetLSForcePileCount());
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(rkik));
    }

    private boolean OpponentMayDrawBattleDestiny(String companion, String place) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("duneSea"));
        var site = place.equals("duneSea") ? scn.GetLSCard("duneSea") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("rkik"), scn.GetLSCard(companion), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        return scn.DSDecisionAvailable("battle destiny?");
    }

    @Test
    public void RkikDnecKeepsOpponentFromDrawingBattleDestinyWhenOnlyJawasDefendAtDuneSea() {
        assertFalse(OpponentMayDrawBattleDestiny("jawa", "duneSea"));
        assertTrue(OpponentMayDrawBattleDestiny("trooper", "duneSea"));
        assertTrue(OpponentMayDrawBattleDestiny("jawa", "marketplace"));
    }
}
