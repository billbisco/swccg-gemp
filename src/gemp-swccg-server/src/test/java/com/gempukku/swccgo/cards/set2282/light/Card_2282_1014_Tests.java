package com.gempukku.swccgo.cards.set2282.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertSameCard;
import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertVersion;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** PC-E1 Lando Calrissian, Unlikely Hero (PC website card list, Dec 2012), a version of 1282_14. */
public class Card_2282_1014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "2282_1014");
                    put("current", "1282_14");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                10, 10,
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
    public void LandoPcE1IdentityAndText() {
        assertVersion("2282_1014", "1282_14", "Lando Calrissian, Unlikely Hero",
                "Adds 3 to anything he pilots. May reveal from hand to take Luxury Yacht into hand from Reserve Deck; reshuffle; and deploy both simultaneously. While piloting (or with a female), adds one battle destiny. During battle, may target a card here. Draw destiny. If destiny < twice the number of scoundrels here, target is forfeit = 0.",
                "PC-E1", LocalDate.of(2012, 12, 12), LocalDate.of(2013, 4, 27));
        assertSameCard("2282_1014", "1282_14");
    }

    @Test
    public void LandoPcE1IsTheSameUniqueCardAsTheCurrentLando() {
        var scn = GetScenario();
        var current = scn.GetLSCard("current");
        var lando = scn.GetLSCard("lando");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), current);
        scn.MoveCardsToLSHand(lando);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        assertFalse(scn.LSDeployAvailable(lando));
    }

    @Test
    public void LandoPcE1TargetsACardHereBeforeDrawingDestiny() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, lando, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(5);
        scn.LSInitiateBattle(site);
        scn.PassResponses("Battle just initiated");
        assertFalse(scn.LSCardActionAvailable(lando, "Draw destiny"));
        assertTrue(scn.LSCardActionAvailable(lando, "Target a card here"));
        scn.LSUseCardAction(lando, "Target a card here");
        assertTrue(scn.LSHasCardChoiceAvailable(trooper));
        assertTrue(scn.LSHasCardChoiceAvailable(lando));
    }

    private VirtualTableScenario GetGameplayScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "2282_1014");
                    put("ladyLuck", "601_49");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("biggs", "1_3");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_171");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private VirtualTableScenario startBattleWithLandoAnd(String companion) {
        var scn = GetGameplayScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("lando"), scn.GetLSCard(companion), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tarkin"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void LandoCalrissianUnlikelyHeroTargetsACardHereBeforeDrawingDestinyAndMakesItForfeitZero() {
        var scn = startBattleWithLandoAnd("biggs");
        var lando = scn.GetLSCard("lando");
        var vader = scn.GetDSCard("vader");

        assertTrue(scn.LSCardActionAvailable(lando, "Target a card here"));
        scn.LSUseCardAction(lando, "Target a card here");
        assertTrue(scn.LSHasCardChoiceAvailable(vader));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("tarkin")));
        scn.LSChooseCard(vader);
        scn.PrepareLSDestiny(1);
        scn.PassAllResponses();

        assertEquals(0, scn.GetForfeit(vader));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(lando, "Target a card here"));
    }

    @Test
    public void LandoCalrissianUnlikelyHeroDoesNotChangeForfeitWhenDestinyEqualsTwiceTheNumberOfScoundrelsHere() {
        var scn = startBattleWithLandoAnd("biggs");
        var lando = scn.GetLSCard("lando");
        var vader = scn.GetDSCard("vader");
        var forfeit = scn.GetForfeit(vader);

        scn.LSUseCardAction(lando, "Target a card here");
        scn.LSChooseCard(vader);
        scn.PrepareLSDestiny(2);
        scn.PassAllResponses();

        assertEquals(forfeit, scn.GetForfeit(vader));
    }

    @Test
    public void LandoCalrissianUnlikelyHeroAddsOneBattleDestinyWithAFemaleOnly() {
        var scn = startBattleWithLandoAnd("leia");
        assertEquals(2, scn.GetLSBattleDestinyCount());

        var other = startBattleWithLandoAnd("biggs");
        assertEquals(1, other.GetLSBattleDestinyCount());
    }

    @Test
    public void LandoCalrissianUnlikelyHeroRevealsFromHandToTakeLadyLuckAndDeployBothSimultaneously() {
        var scn = GetGameplayScenario();
        var lando = scn.GetLSCard("lando");
        var ladyLuck = scn.GetLSCard("ladyLuck");

        scn.StartGame();
        scn.MoveCardsToLSHand(lando);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        scn.MoveCardsToTopOfLSReserveDeck(ladyLuck);
        scn.LSUseCardAction(lando, "Reveal to deploy with Luxury Yacht (Lady Luck)");
        scn.LSChooseCard(ladyLuck);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), ladyLuck);
        assertTrue(scn.IsAboardAsPilot(ladyLuck, lando));
    }

    @Test
    public void LandoCalrissianUnlikelyHeroStatsIconsAndKeywordsAreCorrect() {
        var scn = GetGameplayScenario();
        var card = scn.GetLSCard("lando").getBlueprint();

        assertEquals("Lando Calrissian, Unlikely Hero", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUNDREL);
            add(Keyword.GAMBLER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_8);
        }});
    }

}
