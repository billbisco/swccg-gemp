package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_213_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("objective", "213_31");
                    put("castle", "209_50");
                    put("visage", "213_16");
                    put("chamber", "5_168");
                    put("temple", "213_29");
                    put("brother", "213_6");
                    put("vader", "1_168");
                    put("fett", "5_91");
                    put("jawa", "1_182");
                    put("droid", "1_192");
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_128"),
                StartingSetup.NoDSShields,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HuntDownAndDestroyTheJediVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("Hunt Down And Destroy The Jedi", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Ready() {
        var scn = GetScenario();
        scn.StartGame();
        for (var card : new PhysicalCardImpl[]{scn.GetDSCard("castle"), scn.GetDSCard("visage"), scn.GetDSCard("chamber")})
            assertTrue(card.getZone().isInPlay());
        return scn;
    }

    @Test
    public void HuntDownAndDestroyTheJediVPreventsYouFromDeployingOtherCharacters() {
        var scn = Ready();
        scn.MoveCardsToDSHand(scn.GetDSCard("brother"), scn.GetDSCard("fett"), scn.GetDSCard("jawa"), scn.GetDSCard("droid"));
        scn.EnsureDSForcePile(10);
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("brother")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("fett")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("droid")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("jawa")));
    }

    @Test
    public void HuntDownAndDestroyTheJediVAddsOneToTotalBattleDestinyWithInquisitorAndToInquisitorsDestiny() {
        var scn = Ready();
        assertEquals(scn.GetDSCard("brother").getBlueprint().getDestiny() + 1, scn.game().getModifiersQuerying().getDestiny(scn.gameState(), scn.GetDSCard("brother")), scn.epsilon);
        assertEquals(1, scn.game().getModifiersQuerying().getDestiny(scn.gameState(), scn.GetDSCard("fett")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("brother"), scn.GetLSCard("rebel"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3 + 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void HuntDownAndDestroyTheJediVDeploysCloudCityOrMalachorBattlegroundSiteOncePerTurn() {
        var scn = Ready();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("temple"), scn.GetDSCard("fett"));
        scn.DSUseCardAction(scn.GetDSCard("objective"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("temple"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("temple").getZone().isInPlay());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective")));
    }

    @Test
    public void HuntDownAndDestroyTheJediVFlipsIfVaderAtBattlegroundSiteUnlessLukeOrJediAtOne() {
        for (String other : new String[]{"rebel", "luke", "obi"}) {
            var scn = Ready();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard(other));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(other.equals("rebel"), scn.GetDSCard("objective").isFlipped());
        }
    }
}
