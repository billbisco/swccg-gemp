package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.cards.textstates.OlderVmTexts;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;

public class Card_1115_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("skull", "1115_28");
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
    public void SkullStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("skull").getBlueprint();

        assertEquals("Skull", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    protected VirtualTableScenario GetFullScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("skull", "1115_28");
                    put("scurrier1", "7_52");
                    put("scurrier2", "7_52");
                    put("tauntaun", "3_70");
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
    public void SkullPackAttacksOnlyDuringOpponentsControlPhase() {
        var scn = GetFullScenario();
        var skull = scn.GetLSCard("skull");
        var scurrier1 = scn.GetLSCard("scurrier1");
        var scurrier2 = scn.GetLSCard("scurrier2");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(skull);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(site, scurrier1, scurrier2, trooper);
        assertFalse(scn.LSCardActionAvailable(skull, "Your pack attacks"));

        var scn2 = GetFullScenario();
        scn2.StartGame();
        scn2.MoveCardsToLSHand(scn2.GetLSCard("skull"));
        scn2.SkipToDSTurn(Phase.CONTROL);
        scn2.MoveCardsToLocation(scn2.GetLSStartingLocation(), scn2.GetLSCard("scurrier1"), scn2.GetLSCard("scurrier2"), scn2.GetDSCard("trooper"));
        scn2.DSPass();
        assertTrue(scn2.LSCardActionAvailable(scn2.GetLSCard("skull"), "Your pack attacks"));
    }

    @Test
    public void SkullSinglePackhunterIsAPackAndAParasiteIsNot() {
        var scn = GetFullScenario();
        var skull = scn.GetLSCard("skull");
        var scurrier1 = scn.GetLSCard("scurrier1");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(skull);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(site, scurrier1, trooper);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(skull, "Your pack attacks"));

        // Vine Snakes are parasites, never a pack (Advanced Rulebook, "Creatures - Packhunters")
        var other = OlderVmTexts.scenario("L:skull=" + skull.getBlueprintId(true), "L:snake1=4_7", "L:snake2=4_7", "D:trooper=1_194");
        other.StartGame();
        other.MoveCardsToLSHand(other.GetLSCard("skull"));
        other.SkipToDSTurn(Phase.CONTROL);
        other.MoveCardsToLocation(other.GetLSStartingLocation(), other.GetLSCard("snake1"), other.GetLSCard("snake2"), other.GetDSCard("trooper"));
        other.DSPass();
        assertFalse(other.LSCardActionAvailable(other.GetLSCard("skull"), "Your pack attacks"));
    }

    @Test
    public void SkullPackAttackOnlyLeadMayBeTargetedByWeapons() {
        var scn = GetFullScenario();
        var skull = scn.GetLSCard("skull");
        var scurrier1 = scn.GetLSCard("scurrier1");
        var scurrier2 = scn.GetLSCard("scurrier2");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(skull);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(site, scurrier1, scurrier2, trooper);
        scn.DSPass();

        scn.LSUseCardAction(skull, "Your pack attacks");
        scn.LSChooseCard(scurrier1);
        scn.PassAllResponses();
        assertTrue(scn.gameState().getAttackState() != null);
        var mq = scn.game().getModifiersQuerying();
        assertTrue(mq.getModifiersAffectingCard(scn.gameState(),
                com.gempukku.swccgo.logic.modifiers.ModifierType.MAY_NOT_BE_TARGETED_BY, scurrier2).size() > 0);
        assertEquals(0, mq.getModifiersAffectingCard(scn.gameState(),
                com.gempukku.swccgo.logic.modifiers.ModifierType.MAY_NOT_BE_TARGETED_BY, scurrier1).size());
        // Lead creature: ferocity 2, +1 for each creature in the pack
        assertEquals(4, mq.getFerocity(scn.gameState(), scurrier1, null), scn.epsilon);
        // The others have none
        assertEquals(0, mq.getFerocity(scn.gameState(), scurrier2, null), scn.epsilon);
        assertEquals(2 + 2, mq.getDefenseValue(scn.gameState(), scurrier2), scn.epsilon);
    }

    @Test
    public void SkullUses3ForceToRetrieveACreature() {
        var scn = GetFullScenario();
        var skull = scn.GetLSCard("skull");
        var tauntaun = scn.GetLSCard("tauntaun");
        var scurrier = scn.GetLSCard("scurrier1");

        scn.StartGame();
        scn.MoveCardsToLSHand(skull);
        scn.MoveCardsToTopOfLSLostPile(tauntaun, scurrier);
        scn.SkipToLSTurn(Phase.DEPLOY);

        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardActionAvailable(skull, "retrieve a creature"));
        scn.LSUseCardAction(skull, "retrieve a creature");
        scn.PassAllResponses();
        scn.LSChooseCard(scurrier);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertTrue(scurrier.getZone() == Zone.USED_PILE || scurrier.getZone() == Zone.TOP_OF_USED_PILE);
        assertTrue(tauntaun.getZone() == Zone.LOST_PILE || tauntaun.getZone() == Zone.TOP_OF_LOST_PILE);
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("skull", "1115_28");
                    put("scurrier1", "7_52");
                    put("scurrier2", "7_52");
                    put("tauntaun", "3_70");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("ridge", "8_158");
                    put("ridge2", "8_161");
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
    public void SkullVPackMayThenMoveToAnAdjacentSite() {
        var scn = GetScenarioWithOtherCards();
        var skull = scn.GetLSCard("skull");
        var scurrier1 = scn.GetLSCard("scurrier1");
        var scurrier2 = scn.GetLSCard("scurrier2");
        var trooper = scn.GetDSCard("trooper");
        var forest = scn.GetDSCard("ridge");
        var forest2 = scn.GetDSCard("ridge2");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveLocationToTable(forest2);
        scn.MoveCardsToLSHand(skull);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(forest, scurrier1, scurrier2, trooper);
        scn.DSPass();
        scn.LSUseCardAction(skull, "Your pack attacks");
        scn.LSChooseCard(scurrier1);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Choose adjacent site to move pack to");
        assertTrue(scn.LSHasCardChoiceAvailable(forest2));
        scn.LSChooseCard(forest2);
        scn.PassAllResponses();
        assertAtLocation(forest2, scurrier1, scurrier2);
    }
}
