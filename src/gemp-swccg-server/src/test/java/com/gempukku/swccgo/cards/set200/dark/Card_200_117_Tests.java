package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Combat Readiness */
public class Card_200_117_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "200_117"); // Combat Readiness
                    put("site", "1_295"); // Tatooine: Mos Eisley
                    put("mobilization", "9_129"); // Mobilization Points
                    put("power", "217_24"); // Unlimited Power!
                    put("hunting", "213_15"); // There Are Many Hunting You Now
                    put("reactor", "1_228"); // Reactor Terminal
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                new StartingSetup.StartingLocation("1_289"),
                StartingSetup.NoLSStartingInterrupts,
                COMBAT_READINESS,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CombatReadinessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Combat Readiness", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CombatReadinessDeploysRelatedSiteAndThreeEffectsAlwaysImmuneToAlterAndIsLost() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var site = scn.GetDSCard("site");
        var mobilization = scn.GetDSCard("mobilization");
        var power = scn.GetDSCard("power");
        var hunting = scn.GetDSCard("hunting");
        var reactor = scn.GetDSCard("reactor");

        scn.StartGame();
        assertEquals(Zone.LOCATIONS, site.getZone());
        assertInZone(Zone.SIDE_OF_TABLE, mobilization, power, hunting);
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
        assertFalse(reactor.getZone().isInPlay());
    }

    private static final StartingSetup COMBAT_READINESS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSExpectDecision("Choose starting interrupt");
            scn.DSChooseCard(scn.GetDSCard("card"));
            scn.PassAllResponses();
            assertEquals(3, scn.DSGetSelectableCount());
            scn.DSChooseCard(scn.GetDSCard("mobilization"));
            scn.PassAllResponses();
            scn.DSChooseCard(scn.GetDSCard("power"));
            scn.PassAllResponses();
            scn.DSChooseCard(scn.GetDSCard("hunting"));
            scn.PassAllResponses();
        }
    };
}
