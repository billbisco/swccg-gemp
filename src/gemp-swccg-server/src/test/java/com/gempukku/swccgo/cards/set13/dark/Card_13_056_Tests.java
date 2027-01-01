package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

/** Blizzard 4 */
public class Card_13_056_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "13_56");
                    put("vader", "1_168");
                    put("ozzel", "3_82");
                    put("djas", "1_171");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Blizzard4StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blizzard 4", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals(6, card.getPassengerCapacity());
        assertEquals(2, card.getIconCount(Icon.PILOT));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.REFLECTIONS_III);
            add(Icon.MAINTENANCE);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AT_AT);
        }});
    }

    @Test
    public void Blizzard4WhenDeployedMayDeployImperialWarriorAboardFromReserveDeckForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("ozzel"), scn.GetDSCard("djas"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("ozzel"), scn.GetDSCard("djas"));
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("vader")));
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(4 + 6, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
    }

    /** End of Dark Side's turn with Blizzard 4 on table. */
    private VirtualTableScenario GetEndOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassResponses("required");
        return scn;
    }

    @Test
    public void Blizzard4IsMaintainedForOneForceAtEndOfYourTurn() {
        var scn = GetEndOfTurn();
        int force = scn.GetDSForcePileCount();
        scn.DSChooseOption("Use 1 Force");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void Blizzard4IsPlacedOutOfPlayWhenNotMaintained() {
        var scn = GetEndOfTurn();
        scn.DSChooseOption("Sacrifice");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("card"));
    }
}
