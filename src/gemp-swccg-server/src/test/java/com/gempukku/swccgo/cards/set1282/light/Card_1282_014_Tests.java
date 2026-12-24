package com.gempukku.swccgo.cards.set1282.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertCurrentCard;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertCurrentCard;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Lando Calrissian, Unlikely Hero (1282_14, class Card601_050): the current (Legacy) card. */
public class Card_1282_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "1282_14");
                    put("luck", "601_49");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("system", "1_127");
                    put("ywing", "1_147");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void LandoCalrissianUnlikelyHeroIsTheMasterListText() {
        assertCurrentCard("1282_14", "Lando Calrissian, Unlikely Hero",
                "Adds 3 to power of anything he pilots. May reveal from hand to ▲ Lady Luck and deploy both simultaneously. While piloting (or with a female), adds one battle destiny. During battle, may draw destiny. If destiny < twice the number of scoundrels here, reset a participating card's forfeit to 0.");
    }

    /** The battle action was built but never returned (bug), so it was never offered. */
    @Test
    public void LandoCalrissianUnlikelyHeroMayDrawDestinyDuringBattle() {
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
        assertTrue(scn.LSCardActionAvailable(lando, "Draw destiny"));
    }

    @Test
    public void LandoCalrissianUnlikelyHeroStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lando").getBlueprint();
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
            add(Keyword.GAMBLER);
            add(Keyword.SCOUNDREL);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LANDO);
        }});
    }

    @Test
    public void LandoCalrissianUnlikelyHeroAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        var ywing = scn.GetLSCard("ywing");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, ywing);
        int power = scn.GetPower(ywing);
        scn.BoardAsPilot(ywing, scn.GetLSCard("lando"));
        scn.SkipToLSTurn();
        assertEquals(power + 3, scn.GetPower(ywing));
    }

    @Test
    public void LandoCalrissianUnlikelyHeroIsRevealedFromHandToDeployWithLadyLuck() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        var lando = scn.GetLSCard("lando");
        var luck = scn.GetLSCard("luck");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSHand(lando);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(lando, "Lady Luck"));
        scn.SkipToPhase(Phase.DEPLOY);
        for (int i = 1; i <= 6; i++) {
            scn.MoveCardsToTopOfLSForcePile(scn.GetLSFiller(i));
        }
        scn.MoveCardsToTopOfLSReserveDeck(luck);
        scn.LSUseCardAction(lando, "Lady Luck");
        scn.PassAllResponses();
        scn.LSChooseCard(luck);
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("capacity slot")) {
            scn.LSChoose("Pilot");
            scn.PassAllResponses();
        }
        assertAtLocation(system, luck);
        assertTrue(scn.IsAboardAsPilot(luck, lando));
    }

    private void battleAtChasmWalkway(VirtualTableScenario scn, String companion) {
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("lando"), scn.GetDSCard("vader"));
        if (companion != null) {
            scn.MoveCardsToLocation(site, scn.GetLSCard(companion));
        }
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
    }

    @Test
    public void LandoCalrissianUnlikelyHeroAddsOneBattleDestinyWithAFemale() {
        var scn = GetScenario();
        battleAtChasmWalkway(scn, "leia");
        // one for ability, one for Lando
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LandoCalrissianUnlikelyHeroAddsNoBattleDestinyWithAMale() {
        var scn = GetScenario();
        battleAtChasmWalkway(scn, "han");
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LandoCalrissianUnlikelyHeroResetsForfeitWhenDestinyIsLessThanTwiceTheScoundrels() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var vader = scn.GetDSCard("vader");
        battleAtChasmWalkway(scn, null);
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(lando, "Draw destiny");
        scn.PassAllResponses();
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(vader));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(lando, "Draw destiny"));
    }

    @Test
    public void LandoCalrissianUnlikelyHeroDoesNothingWhenDestinyEqualsTwiceTheScoundrels() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var vader = scn.GetDSCard("vader");
        battleAtChasmWalkway(scn, null);
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(lando, "Draw destiny");
        scn.PassAllResponses();
        assertFalse(scn.LSDecisionAvailable("Target card"));
        assertEquals(8, scn.GetForfeit(vader));
    }

    @Test
    public void LandoCalrissianUnlikelyHeroMayDrawDestinyOnlyInABattleHeIsIn() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("lando"), "Draw destiny"));
    }
}
