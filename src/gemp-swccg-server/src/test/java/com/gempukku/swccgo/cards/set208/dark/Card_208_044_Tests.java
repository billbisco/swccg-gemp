package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("operational", "208_44");
                    put("krennic", "207_20"); // Director Orson Krennic
                    put("jedha", "208_50"); // Jedha
                    put("city", "209_49"); // Jedha: Jedha City
                    put("tatooine", "1_289"); // Tatooine
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("2_143"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.DeclineDSStartingInterrupt,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OperationalAsPlannedStatsAreCorrect() {
        /**
         * Title: Operational As Planned
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_STARTING
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Death Star Ii, Virtual Set 8
         * Set: Virtual Set 8
         * Lore: 'We shall double our efforts.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("operational").getBlueprint();

        assertEquals("Operational As Planned", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'We shall double our efforts.'", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario ReadyToPlay(int force) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("operational"));
        scn.SkipToDSTurn();
        scn.DSActivateForceCheat(9);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("krennic"), scn.GetDSCard("jedha"), scn.GetDSCard("city"), scn.GetDSCard("tatooine"), scn.GetDSCard("vader"));
        return scn;
    }

    @Test
    public void OperationalAsPlannedUsesOneForceToDeployKrennicOrJedhaLocation() {
        //test1: Krennic, or a Jedha location; nothing else; test2: 1 Force and his deploy cost; test3: used Interrupt
        var scn = ReadyToPlay(9);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("operational"));
        scn.PassAllResponses();
        for (String name : List.of("krennic", "jedha")) assertTrue(DSMayChoose(scn, name)); //test1
        assertTrue(DSOnlySees(scn, "tatooine"));
        assertTrue(DSOnlySees(scn, "vader"));
        scn.DSChooseCard(scn.GetDSCard("krennic"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("krennic"));
        assertEquals(force - 1 - 3, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("operational")); //test3
    }

    @Test
    public void OperationalAsPlannedNeedsOneForce() {
        var scn = ReadyToPlay(0);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("operational")));
    }

    /** Dark Side plays the card as its Starting Interrupt if that is allowed. */
    private VirtualTableScenario StartWithInterrupt(boolean deathStar, boolean effects) {
        var interrupt = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return new HashMap<>(); }

            @Override
            public void Setup(VirtualTableScenario scn) {
                if (deathStar) scn.DSChooseCard(scn.GetDSCard("operational"));
            }
        };
        var scn = new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("operational", "208_44");
                    put("superlaser", "2_161"); // Superlaser
                    put("hours", "1_212"); // Dark Hours (does not deploy on table)
                    put("plans", "2_120"); // Hyperwave Scan (not immune to Alter)
                    if (effects) {
                        put("crush", "109_9"); // Crush The Rebellion
                        put("fanfare", "11_69"); // Fanfare
                        put("hutt", "112_17"); // Power Of The Hutt
                    }
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation,
                deathStar ? StartingSetup.DSStartingLocation("2_143") : StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, interrupt,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame(false);
        return scn;
    }

    private void DeploySuperlaser(VirtualTableScenario scn) {
        for (int i = 0; i < 6 && !scn.GetDSCard("superlaser").getZone().isInPlay(); i++) {
            if (DSMayChoose(scn, "superlaser")) scn.DSChooseCard(scn.GetDSCard("superlaser"));
            else scn.PassAllResponses();
        }
        assertTrue(scn.GetDSCard("superlaser").getZone().isInPlay());
    }

    @Test
    public void OperationalAsPlannedStartingDeploysSuperlaserAndTwoEffectsWithDeathStarOnTable() {
        //test1: Superlaser; test2: Effects that deploy on table and are always immune to Alter; test3: two; test4: the Interrupt goes to hand
        var scn = StartWithInterrupt(true, true);
        DeploySuperlaser(scn); //test1
        for (int i = 0; i < 6 && !DSMayChoose(scn, "crush"); i++) scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "crush")); //test2
        assertTrue(DSMayChoose(scn, "hutt"));
        assertTrue(!DSMayChoose(scn, "hours"));
        assertTrue(!DSMayChoose(scn, "plans"));
        scn.DSChooseCard(scn.GetDSCard("crush"));
        for (int i = 0; i < 6 && !DSMayChoose(scn, "fanfare"); i++) scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("fanfare"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("crush"), scn.GetDSCard("fanfare")); //test3
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("hutt"));
        assertInHand(scn.GetDSCard("operational")); //test4
    }

    @Test
    public void OperationalAsPlannedStartingDeploysSuperlaserWithoutAnyEffect() {
        var scn = StartWithInterrupt(true, false);
        DeploySuperlaser(scn);
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("operational"));
    }

    @Test
    public void OperationalAsPlannedMayNotStartWithoutDeathStarOnTable() {
        var scn = StartWithInterrupt(false, true);
        assertFalse(scn.GetDSCard("superlaser").getZone().isInPlay());
        assertFalse(scn.GetDSCard("crush").getZone().isInPlay());
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    @Test
    public void OperationalAsPlannedStartingUpToTwoEffectsMayBeNone() {
        var scn = StartWithInterrupt(true, true);
        DeploySuperlaser(scn);
        for (int i = 0; i < 6 && !DSMayChoose(scn, "crush"); i++) scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "crush"));
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("crush"), scn.GetDSCard("fanfare"), scn.GetDSCard("hutt"));
        assertInHand(scn.GetDSCard("operational"));
    }
}
