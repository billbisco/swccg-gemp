package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_200_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("assault", "200_59");
                    put("fighter", "12_90");
                    put("fighter2", "12_90");
                    put("xwing", "1_146");
                    put("missiles", "9_87");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("devastator", "1_301");
                }},
                20, 20,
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
    public void AcclamatorClassAssaultShipStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("assault").getBlueprint();

        assertEquals("Acclamator-Class Assault Ship", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(4, card.getPilotCapacity());
        assertEquals(4, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.CLONE_ARMY);
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    /** Attrition against Dark Side with a battle destiny of 3. */
    private int Attrition(String companion) {
        var scn = GetScenario();
        var assault = scn.GetLSCard("assault");
        var devastator = scn.GetDSCard("devastator");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, assault, devastator, scn.GetLSCard(companion), scn.GetLSCard("fighter2"));
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void AcclamatorClassAssaultShipAddsOneToAttritionForEachPilotedRepublicStarshipHere() {
        // Assault Ship itself, one Naboo Defense Fighter, and perhaps the other starfighter
        assertEquals(5, Attrition("xwing"));
        assertEquals(6, Attrition("fighter"));
    }

    @Test
    public void AcclamatorClassAssaultShipConcussionMissilesMayDeployAboard() {
        var scn = GetScenario();
        var assault = scn.GetLSCard("assault");
        var missiles = scn.GetLSCard("missiles");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, assault);
        scn.MoveCardsToLSHand(missiles);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(missiles);
        scn.LSChooseCard(assault);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(assault, missiles));
    }

    @Test
    public void AcclamatorClassAssaultShipPermanentPilotProvidesAbilityTwo() {
        var scn = GetScenario();
        var assault = scn.GetLSCard("assault");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, assault);
        assertEquals(2, scn.GetLSAbilityAtLocation(system));
    }
}
