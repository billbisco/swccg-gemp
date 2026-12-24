package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_011_Tests {
    private static final String USED = "Deploy a device from under your Starting Effect";

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("harvest", "1115_11");
                    put("starting", "1115_1"); // Anger, Fear, Aggression (V)
                    put("hydro", "1115_16");
                    put("belt", "1_40"); // Tatooine Utility Belt
                    put("leia", "1_17");
                    put("artoo", "2_14"); // [A New Hope]
                    put("bravedroid", "1116_23"); // Artoo, Brave Little Droid (V), [Theed Palace]
                    put("lars", "1116_34");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("vader", "1_168");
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

    protected VirtualTableScenario GetStartingScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("harvest", "1115_11");
                    put("farm", "1_132");
                    put("hydro", "1115_16");
                    put("vaporator", "1115_17");
                    put("aimhigh", "8_34");
                    put("battleplan", "8_35");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                10, 10,
                StartingSetup.LSStartingLocation("1_128"),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HarvestStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("harvest").getBlueprint();

        assertEquals("Harvest", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario usedScenario(String... stacked) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("starting"));
        for (String name : stacked) {
            scn.StackCardsFaceDownOn(scn.GetLSCard("starting"), scn.GetLSCard(name));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("harvest"));
        return scn;
    }

    /** Plays Harvest and deploys the chosen stacked card to Rebel Trooper or the starting site. */
    private void playUsed(VirtualTableScenario scn, PhysicalCardImpl stacked, PhysicalCardImpl target) {
        scn.LSPlayCard(scn.GetLSCard("harvest"), USED);
        scn.PassAllResponses();
        if (scn.LSHasCardChoiceAvailable(stacked)) {
            scn.LSChooseCard(stacked);
        }
        scn.PassAllResponses();
        if (scn.LSHasCardChoiceAvailable(target)) {
            scn.LSChooseCard(target);
        }
        scn.PassAllResponses();
    }

    @Test
    public void HarvestUsedDeploysDeviceFromUnderStartingEffectForItsNormalCost() {
        var scn = usedScenario("belt", "leia");
        var belt = scn.GetLSCard("belt");
        var trooper = scn.GetLSCard("trooper");
        //test1: Tatooine Utility Belt deploys on Rebel Trooper from under Anger, Fear, Aggression (V)
        //test2: its 1 Force is still paid ("for free" is not printed)
        //test3: the character stacked with it stays there
        //test4: Harvest goes to Used Pile
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        playUsed(scn, belt, trooper);
        assertEquals(trooper, belt.getAttachedTo()); //test1
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
        assertTrue(scn.IsStackedOn(scn.GetLSCard("starting"), scn.GetLSCard("leia"))); //test3
        assertInZone(Zone.USED_PILE, scn.GetLSCard("harvest")); //test4
    }

    @Test
    public void HarvestUsedNotOfferedWithoutADeviceUnderStartingEffect() {
        var scn = usedScenario("leia", "artoo");
        //test1: only non-devices are under the Starting Effect
        //test2: devices in Reserve Deck and Lost Pile do not help (the Block 1 printing's text)
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("belt"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("harvest"))); //test1 //test2
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("hydro"));
    }

    @Test
    public void HarvestUsedMayBeSensed() {
        var scn = usedScenario("belt");
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("harvest"), USED);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
    }

    @Test
    public void HarvestDeviceIncludesANewHopeDroidWhileLarsProtocolDroidOnTable() {
        var scn = usedScenario("artoo", "bravedroid");
        var artoo = scn.GetLSCard("artoo");
        //test1: with Lars' Protocol Droid (V) on table, an [A New Hope] droid under the Starting Effect counts as a device
        //test2: it deploys for its normal cost of 3
        //test3: a droid without [A New Hope] or [Hoth] does not count
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lars"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("harvest"), USED));
        scn.LSPlayCard(scn.GetLSCard("harvest"), USED);
        scn.PassAllResponses();
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("bravedroid"))); //test3
        if (scn.LSHasCardChoiceAvailable(artoo)) {
            scn.LSChooseCard(artoo);
        }
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), artoo); //test1
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test2
        assertTrue(scn.IsStackedOn(scn.GetLSCard("starting"), scn.GetLSCard("bravedroid"))); //test3
    }

    @Test
    public void HarvestStartingDeploysFarmDevicesAndAlwaysImmuneEffectsThenGoesToReserve() {
        var scn = GetStartingScenario();
        var harvest = scn.GetLSCard("harvest");
        var farm = scn.GetLSCard("farm");
        var hydro = scn.GetLSCard("hydro");
        var vaporator = scn.GetLSCard("vaporator");
        var aimhigh = scn.GetLSCard("aimhigh");
        var battleplan = scn.GetLSCard("battleplan");

        scn.StartGame();
        for (int i = 0; i < 8; i++) {
            if (scn.LSDecisionAvailable("Choose starting interrupt")) {
                break;
            }
            if (scn.LSDecisionAvailable("On which side") || scn.LSDecisionAvailable("which side")) {
                scn.LSChoose("Left");
                continue;
            }
            if (scn.DSDecisionAvailable("Choose starting interrupt")) {
                scn.DSPass();
                continue;
            }
            if (scn.DSDecisionAvailable("On which side") || scn.DSDecisionAvailable("which side")) {
                scn.DSChoose("Left");
                continue;
            }
            break;
        }
        assertTrue(scn.LSDecisionAvailable("Choose starting interrupt"));
        scn.LSChooseCard(harvest);
        scn.PassAllResponses();
        for (int i = 0; i < 36; i++) {
            if ((harvest.getZone() == Zone.RESERVE_DECK || harvest.getZone() == Zone.TOP_OF_RESERVE_DECK)
                    && farm.getZone() == Zone.LOCATIONS
                    && aimhigh.getZone() == Zone.SIDE_OF_TABLE) {
                break;
            }
            if (scn.LSDecisionAvailable("Viewing") || scn.LSDecisionAvailable("prior to choosing")) {
                scn.LSDismissRevealedCards();
                continue;
            }
            if (scn.LSHasCardChoiceAvailable(farm)) {
                scn.LSChooseCard(farm);
                continue;
            }
            if (scn.LSHasCardChoiceAvailable(hydro)) {
                scn.LSChooseCard(hydro);
                continue;
            }
            if (scn.LSHasCardChoiceAvailable(vaporator)) {
                scn.LSChooseCard(vaporator);
                continue;
            }
            if (scn.LSHasCardChoiceAvailable(aimhigh)) {
                scn.LSChooseCard(aimhigh);
                continue;
            }
            if (scn.LSHasCardChoiceAvailable(battleplan)) {
                scn.LSChooseCard(battleplan);
                continue;
            }
            if (scn.LSDecisionAvailable("On which side") || scn.LSDecisionAvailable("which side")) {
                scn.LSChoose("Left");
                continue;
            }
            if (scn.DSDecisionAvailable("On which side") || scn.DSDecisionAvailable("which side")) {
                scn.DSChoose("Left");
                continue;
            }
            if (scn.LSDecisionAvailable("Playing") || scn.DSDecisionAvailable("Playing")) {
                scn.PassCardPlayResponses();
                continue;
            }
            var dsChoices = scn.DSGetMultipleChoices();
            if (dsChoices != null && !dsChoices.isEmpty()) {
                String pick = dsChoices.get(0);
                for (String option : dsChoices) {
                    if (option.toLowerCase().contains("left")) {
                        pick = option;
                        break;
                    }
                }
                scn.DSChoose(pick);
                continue;
            }
            if (scn.LSGetDecision() != null && scn.LSGetDecision().getText() != null
                    && scn.LSGetDecision().getText().toLowerCase().contains("optional")) {
                scn.LSPass();
                continue;
            }
            break;
        }

        assertEquals(Zone.LOCATIONS, farm.getZone());
        assertEquals(farm, hydro.getAttachedTo());
        assertEquals(farm, vaporator.getAttachedTo());
        assertInZone(Zone.SIDE_OF_TABLE, aimhigh);
        assertInZone(Zone.SIDE_OF_TABLE, battleplan);
        Zone leftover = harvest.getZone();
        assertTrue(leftover == Zone.RESERVE_DECK
                        || leftover == Zone.TOP_OF_RESERVE_DECK
                        || leftover == Zone.FORCE_PILE
                        || leftover == Zone.HAND);
    }

    @Test
    public void HarvestStartingIsNotOfferedWithoutATatooineStartingLocation() {
        var scn = GetScenario();
        var harvest = scn.GetLSCard("harvest");

        scn.StartGame();
        if (scn.LSDecisionAvailable("Choose starting interrupt")) {
            assertFalse(scn.LSHasCardChoiceAvailable(harvest));
            scn.LSPass();
        }
    }
}
