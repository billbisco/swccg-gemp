package com.gempukku.swccgo.cards.set204.light;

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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("okay", "204_17");
                    put("finn", "204_6");
                    put("luke", "1_19");
                    put("villager", "204_13");
                    put("shipyard", "204_27");
                    put("saber", "1_155");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                }},
                20,
                20,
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
    public void AreYouOkayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("okay").getBlueprint();

        assertEquals("Are You Okay?", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario BlasterFiredAt(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("okay"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("finn"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("blaster"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("Fire");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        return scn;
    }

    @Test
    public void AreYouOkaySubtractsTwoFromDestinyTargetingDefenseValueOfNonJediEpisodeSevenCharacter() {
        //test1: destiny 5 - 2 does not exceed Finn's defense value of 3; test2: Used Interrupt
        var scn = BlasterFiredAt("finn", 5);
        var okay = scn.GetLSCard("okay");
        var finn = scn.GetLSCard("finn");
        scn.LSPlayCard(okay, "Subtract 2");
        scn.PassAllResponses();
        assertFalse(finn.isHit()); //test1
        assertInZone(Zone.USED_PILE, okay); //test2
    }

    @Test
    public void AreYouOkayDoesNotProtectCharacterWithoutEpisodeSevenIcon() {
        var scn = BlasterFiredAt("luke", 5);
        var okay = scn.GetLSCard("okay");
        var luke = scn.GetLSCard("luke");
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        assertInHand(okay);
    }

    private VirtualTableScenario VillagerForfeitedAtShipyard(boolean duringOwnTurn) {
        var scn = GetScenario();
        var shipyard = scn.GetLSCard("shipyard");
        scn.StartGame();
        scn.MoveLocationToTable(shipyard);
        scn.MoveCardsToLSHand(scn.GetLSCard("okay"));
        scn.MoveCardsToLocation(shipyard, scn.GetLSCard("villager"), scn.GetDSCard("vader"));
        if (duringOwnTurn) {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(4);
            scn.LSInitiateBattle(shipyard);
        }
        else {
            scn.LSActivateForceCheat(4);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(shipyard);
        }
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("villager"));
        return scn;
    }

    @Test
    public void AreYouOkayDeploysCharacterJustForfeitedFromJakkuSiteDuringYourTurn() {
        //test1: uses 1 Force; test2: back at the same site
        var scn = VillagerForfeitedAtShipyard(true);
        var okay = scn.GetLSCard("okay");
        var villager = scn.GetLSCard("villager");
        var shipyard = scn.GetLSCard("shipyard");
        int force = scn.GetLSForcePileCount();
        scn.PassResponses("FORFEITED_TO_LOST_PILE_FROM_TABLE");
        scn.LSPlayCard(okay, "Deploy");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
        assertAtLocation(shipyard, villager); //test2
    }

    @Test
    public void AreYouOkayDoesNotDeployForfeitedCharacterDuringOpponentsTurn() {
        var scn = VillagerForfeitedAtShipyard(false);
        var okay = scn.GetLSCard("okay");
        var villager = scn.GetLSCard("villager");
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(okay));
        assertInZone(Zone.LOST_PILE, villager);
    }
}
