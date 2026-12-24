package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Fallen Portal */
public class Card_6_066_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_66"); // Fallen Portal
                    put("han", "1_11"); // Han Solo
                    put("nudj", "4_5"); // Nudj
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("portalSite", "8_69"); // Endor: Back Door
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("vader", "1_168"); // Darth Vader
                    put("rancor", "6_139"); // Rancor
                    put("pit", "6_166"); // Jabba's Palace: Rancor Pit
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FallenPortalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Fallen Portal", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side initiates a battle against Han with Tarkin (ability 3), a stormtrooper (ability 1) and another stormtrooper. */
    private VirtualTableScenario GetBattleScenario(String site, boolean darkInitiates) {
        var scn = GetScenario();
        var location = site == null ? scn.GetDSStartingLocation() : scn.GetLSCard(site);
        scn.StartGame();
        if (site != null)
            scn.MoveLocationToTable(location);
        scn.MoveCardsToLocation(location, scn.GetLSCard("han"), scn.GetDSCard("tarkin"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (darkInitiates) {
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(location);
        } else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(location);
        }
        scn.PassForceUseResponses();
        return scn;
    }

    private void DropPortalOnTarkinAndTrooper(VirtualTableScenario scn) {
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertEquals(2, scn.LSGetChoiceMax());
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("han")));
        scn.LSChooseCards(scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
    }

    @Test
    public void FallenPortalTargetsAreLostWhenDestinyPlusTwoExceedsTotalDefenseValue() {
        var scn = GetBattleScenario("bay", true);
        scn.PrepareLSDestiny(3); // 3 + 2 > 3 + 1
        DropPortalOnTarkinAndTrooper(scn);
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
        assertAtLocation(scn.GetLSCard("bay"), scn.GetDSFiller(2));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void FallenPortalTargetsStayWhenDestinyPlusTwoEqualsTotalDefenseValue() {
        var scn = GetBattleScenario("bay", true);
        scn.PrepareLSDestiny(2); // 2 + 2 = 3 + 1
        DropPortalOnTarkinAndTrooper(scn);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("bay"), scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
    }

    @Test
    public void FallenPortalTargetStaysWhenTheDestinyDrawFails() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetLSCard("han"), scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        scn.DSInitiateBattle(bay);
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSFiller(1)); // defense value 1
        scn.PassAllResponses();
        assertAtLocation(bay, scn.GetDSFiller(1));
    }

    @Test
    public void FallenPortalMayBePlayedAtBackDoor() {
        var scn = GetBattleScenario("portalSite", true);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void FallenPortalMayNotBePlayedAtAnotherSite() {
        var scn = GetBattleScenario(null, true);
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSAnyDecisionsAvailable()); // no response to the initiation is offered
    }

    @Test
    public void FallenPortalMayNotBePlayedWhenYouInitiateTheBattle() {
        var scn = GetBattleScenario("bay", false);
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void FallenPortalTargetsCharactersThatAttackYourCreature() {
        var scn = GetScenario();
        var site = scn.GetLSCard("portalSite");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("nudj"), scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSUseCardAction(site, "attack");
        scn.PassForceUseResponses();
        scn.PrepareLSDestiny(3);
        DropPortalOnTarkinAndTrooper(scn);
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
    }

    private VirtualTableScenario AttackedByRancor(int destiny) {
        var scn = GetScenario();
        var pit = scn.GetDSCard("pit");
        scn.StartGame();
        scn.MoveLocationToTable(pit);
        scn.SkipToLSTurn();
        scn.MoveCardsToLocation(pit, scn.GetLSCard("han"), scn.GetDSCard("rancor"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSCard("rancor"), "attack");
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("rancor"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void FallenPortalTargetsAnAttackingCreature() {
        assertInZone(Zone.LOST_PILE, AttackedByRancor(4).GetDSCard("rancor")); // 4 + 2 > 5
        var scn = AttackedByRancor(3); // 3 + 2 = 5
        assertAtLocation(scn.GetDSCard("pit"), scn.GetDSCard("rancor"));
    }
}
