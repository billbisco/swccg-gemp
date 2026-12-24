package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pathetic", "13_6"); // Another Pathetic Lifeform ([Reflections III])
                    put("tibrin", "6_87"); // Tibrin
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("pilot", "601_19");
                    put("pilot2", "601_19");
                    put("scout", "1_305"); // TIE Scout
                    put("speeder", "1_310"); // Ubrikkian 9000 Z001 (transport vehicle)
                    put("bespin", "5_165"); // Bespin: Cloud City (cloud sector)
                    put("casino", "7_269"); // Cloud City: Casino (exterior)
                    put("rodian", "2_104"); // Rodian (not unique)
                    put("vader", "1_168");
                    put("collaboration", "1_239"); // Dark Collaboration
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("motti", "1_164"); // Admiral Motti
                    put("casino2", "7_270"); // Cloud City: Downtown Plaza (exterior)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MercenaryPilotStatsAreCorrect() {
        /**
         * Title: Mercenary Pilot
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNRESTRICTED
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 1
         * Forfeit: 3
         * Icons: Alien, Premium, Pilot, Warrior, Legacy Block 8
         * Keywords: Smuggler
         * Set: Virtual Block 8
         * Lore: Smugglers. Candidates who resent authority often abandon Imperial academies to sell their piloting skills to criminals. Will work for any high paying crime syndicate.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("pilot").getBlueprint();

        assertEquals("Mercenary Pilot", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Smugglers. Candidates who resent authority often abandon Imperial academies to sell their piloting skills to criminals. Will work for any high paying crime syndicate.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void MercenaryPilotAddsTwoToPowerOfAnythingHePilotsOrDrives() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("scout"));
        int power = scn.GetPower(scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("pilot"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("scout")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("speeder"));
        scn.BoardAsPilot(scn.GetDSCard("speeder"), scn.GetDSCard("pilot2"));
        assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("speeder")));
    }

    private int DestiniesWhenDriving(boolean driving) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("speeder"), scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        if (driving) scn.BoardAsPilot(scn.GetDSCard("speeder"), scn.GetDSCard("pilot"));
        else scn.BoardAsPassenger(scn.GetDSCard("speeder"), scn.GetDSCard("pilot"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void MercenaryPilotAddsOneBattleDestinyWhenDrivingTransportVehicle() {
        assertEquals(2, DestiniesWhenDriving(true));
        assertEquals(1, DestiniesWhenDriving(false));
    }

    private VirtualTableScenario WithCloudSector(boolean piloting, PhysicalCardImpl site, VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetDSCard("casino"));
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        assertTrue(scn.IsRelatedTo(scn.GetDSCard("casino"), scn.GetLSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetDSCard("scout"));
        if (piloting) scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("pilot"));
        else scn.BoardAsPassenger(scn.GetDSCard("scout"), scn.GetDSCard("pilot"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void MercenaryPilotPilotingAtCloudSectorAddsOneBattleDestinyAtRelatedExteriorSite() {
        //test1: at a related exterior site; test2: not at an interior site; test3: not when only a passenger; test4: not at an unrelated site
        var scn = Start();
        assertEquals(2, WithCloudSector(true, scn.GetDSCard("casino"), scn).GetDSBattleDestinyCount()); //test1
        scn = Start();
        assertEquals(1, WithCloudSector(true, scn.GetLSStartingLocation(), scn).GetDSBattleDestinyCount()); //test2
        scn = Start();
        assertEquals(1, WithCloudSector(false, scn.GetDSCard("casino"), scn).GetDSBattleDestinyCount()); //test3
        scn = Start();
        assertEquals(1, WithCloudSector(true, scn.GetDSStartingLocation(), scn).GetDSBattleDestinyCount()); //test4
    }

    @Test
    public void MercenaryPilotAddsBattleDestinyFromCloudSectorOncePerTurn() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("casino2"));
        WithCloudSector(true, scn.GetDSCard("casino"), scn);
        assertEquals(2, scn.GetDSBattleDestinyCount());
        scn.MoveCardsToLocation(scn.GetDSCard("casino2"), scn.GetLSCard("luke"), scn.GetDSCard("tarkin"));
        for (int i = 0; i < 60 && !scn.AwaitingDSBattlePhaseActions(); i++) Step(scn);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("casino2"));
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    private int DrawsAllowed(boolean mercenary) {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("pathetic"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"), scn.GetDSCard("rodian"), scn.GetLSCard("ben"));
        if (mercenary) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("pilot"));
        scn.MoveCardsToDSHand(scn.GetDSCard("collaboration"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("collaboration"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSBattleDestinyCount());
        return scn.GetDSBattleDestinyLimit();
    }

    @Test
    public void MercenaryPilotMakesAnotherPatheticLifeformIgnoreYourNonUniqueAliens() {
        assertEquals(2, DrawsAllowed(false));
        assertTrue(DrawsAllowed(true) > 2);
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
