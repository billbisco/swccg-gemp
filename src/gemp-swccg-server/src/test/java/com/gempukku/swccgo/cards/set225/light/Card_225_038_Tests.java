package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_038_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "225_38"); // Captain Han Solo (V)
                    put("chewie", "15_3"); // Chewbacca
                    put("leia", "1_17"); // Leia Organa
                    put("wedge", "15_16"); // Wedge
                    put("blaster", "1_154"); // Han's Heavy Blaster Pistol
                    put("rifle", "1_153"); // Blaster Rifle
                    put("lando", "5_5"); // Lando Calrissian, [Cloud City]
                    put("oldLando", "13_27"); // Lando Calrissian, Scoundrel, not [Cloud City]
                    put("falcon", "1_143"); // Millennium Falcon
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("fett", "15_157"); // Boba Fett
                    put("sith", "15_165"); // Lord Vader, Lord Of The Sith
                    put("guard", "15_161"); // Emperor's Royal Guard
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CaptainHanSoloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("han").getBlueprint();
        assertEquals("Captain Han Solo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.CAPTAIN);
        }});
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void CaptainHanSoloAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        assertEquals(6, scn.GetPower(scn.GetLSCard("falcon")));
    }

    /** Battle destinies that Light Side draws in a battle against Boba Fett with these characters. */
    private int BattleDestinies(String... characters) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        for (String character : characters)
            scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        scn.MoveCardsToLocation(site, scn.GetDSCard("fett"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void CaptainHanSoloDrawsBattleDestinyIfUnableToOtherwiseTwoWithChewieOrLeia() {
        assertEquals(1, BattleDestinies("han"));
        assertEquals(2, BattleDestinies("han", "chewie"));
        assertEquals(2, BattleDestinies("han", "leia"));
        assertEquals(1, BattleDestinies("han", "wedge"));
        assertEquals(1, BattleDestinies("wedge", "chewie"));
    }

    @Test
    public void CaptainHanSoloDeploysHisBlasterFromReserveDeckOnHimself() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(blaster, scn.GetLSCard("rifle"));
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(han, "from Lost Pile"));
        scn.LSUseCardAction(han, "from Reserve Deck");
        assertTrue(LSMayChoose(scn, blaster));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("rifle")));
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(han, blaster));
    }

    @Test
    public void CaptainHanSoloDeploysHisBlasterFromLostPileForOneForceLost() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.MoveCardsToTopOfLSLostPile(blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(han, "from Lost Pile");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(blaster))
            scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(han, blaster));
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void CaptainHanSoloMayNotBeTargetedByVadersGameText() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("wedge"), scn.GetDSCard("vader"), scn.GetDSCard("fett"));
        assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("vader")).accepts(scn.game(), scn.GetLSCard("han")));
        assertTrue(Filters.canBeTargetedBy(scn.GetDSCard("vader")).accepts(scn.game(), scn.GetLSCard("wedge")));
        assertTrue(Filters.canBeTargetedBy(scn.GetDSCard("fett")).accepts(scn.game(), scn.GetLSCard("han")));
    }

    @Test
    public void CaptainHanSoloTakesCloudCityLandoIntoHandWhenJustLost() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var lando = scn.GetLSCard("lando");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, han, scn.GetDSCard("sith"), scn.GetDSCard("fett"), scn.GetDSCard("guard"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("Choose Force to lose or a card from battle to forfeit"); ++i) {
            if (scn.DSDecisionAvailable("battle destiny?"))
                scn.DSChooseNo();
            else if (scn.LSDecisionAvailable("battle destiny?"))
                scn.LSChooseNo();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.MoveCardsToBottomOfLSReserveDeck(lando, scn.GetLSCard("oldLando"));
        scn.LSChooseCard(han);
        for (int i = 0; i < 8 && !(scn.LSDecisionAvailable("optional") && scn.LSCardActionAvailable(han)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(han, "Take [Cloud City] Lando into hand");
        assertTrue(LSMayChoose(scn, lando));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("oldLando")));
        scn.LSChooseCard(lando);
        scn.PassAllResponses();
        assertInHand(lando);
        assertInZone(Zone.LOST_PILE, han);
    }
}
