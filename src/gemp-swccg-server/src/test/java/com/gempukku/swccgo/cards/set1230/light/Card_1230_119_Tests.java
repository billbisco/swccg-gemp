package com.gempukku.swccgo.cards.set1230.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_119_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("transport", "1230_119");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("devastator", "1_301"); // armor 6
                    put("tie", "1_304");
                }},
                10, 10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MediumTransportStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("transport").getBlueprint();

        assertEquals("Medium Transport", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals("Passenger and cargo transport built by Gallofree Yards. Enormous cargo bays can be outfitted to safely accommodate large numbers of troops, munitions or supplies.", card.getLore());
        assertEquals(0, card.getPilotCapacity());
        assertEquals(0, card.getPassengerCapacity());
        assertEquals(0, card.getVehicleCapacity());
        assertFalse(card.isDeploysLikeStarfighter());
        assertFalse(card.isMovesLikeStarfighter());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TRANSPORT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MEDIUM_TRANSPORT);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void MediumTransportPermanentPilotProvidesNoAbility() {
        var scn = GetScenario();
        var transport = scn.GetLSCard("transport");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), transport);
        assertEquals(0, scn.GetAbility(transport));
        assertEquals(0, scn.GetPower(transport));
    }

    private VirtualTableScenario battleAgainstDevastator() {
        var scn = GetScenario();
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard("transport"), scn.GetLSCard("corvette"),
                scn.GetDSCard("devastator"), scn.GetDSCard("tie"));
        scn.LSActivateForceCheat(2);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    private VirtualTableScenario targetDevastatorDrawing(int destiny) {
        var scn = battleAgainstDevastator();
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("transport"), "Target opponent's capital starship");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("tie")));
        scn.LSChooseCard(scn.GetDSCard("devastator"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void MediumTransportAndTargetAreLostIfDestinyPlusTwoExceedsDefenseValue() {
        var scn = targetDevastatorDrawing(5);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("devastator"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("transport"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("corvette"));
    }

    @Test
    public void MediumTransportAndTargetRemainIfDestinyPlusTwoEqualsDefenseValue() {
        var scn = targetDevastatorDrawing(4);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("devastator"), scn.GetLSCard("transport"));
    }

    @Test
    public void MediumTransportMayTargetOnlyDuringBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("transport"), scn.GetDSCard("devastator"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("transport"), "Target opponent's capital starship"));
    }

    @Test
    public void MediumTransportMayTargetOnlyOncePerBattle() {
        var scn = targetDevastatorDrawing(4);
        // Dark Side answers with a weapons segment pass; Medium Transport and its target are both still here
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("transport"), "Target opponent's capital starship"));
    }
}
