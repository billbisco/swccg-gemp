package com.gempukku.swccgo.cards.set14.light;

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

public class Card_14_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fighter", "14_58");
                    put("naboo", "12_78");
                    put("bay", "14_48");
                }},
                new HashMap<>() {{
                    put("flagship", "14_114");
                }},
                20, 20,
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
    public void BravoFighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fighter").getBlueprint();

        assertEquals("Bravo Fighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.N_1_STARFIGHTER);
        }});
    }

    @Test
    public void BravoFighterPermanentPilotProvidesAbilityOfThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetLSCard("naboo"), scn.GetLSCard("fighter"));
        assertEquals(3, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("fighter"), true), scn.epsilon);
    }

    /** Bravo Fighter is landed at the Blockade Flagship's docking bay and draws the given destiny. */
    private VirtualTableScenario Attempt(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetLSCard("naboo"), scn.GetDSCard("flagship"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("fighter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("fighter"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void BravoFighterBlowsAwayBlockadeFlagshipWhenDestinyIsMoreThanSix() {
        var scn = Attempt(7);
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("flagship").getZone().isInPlay());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("fighter"));
    }

    @Test
    public void BravoFighterFailsWhenDestinyIsSix() {
        var scn = Attempt(6);
        assertTrue(scn.GetDSCard("flagship").getZone().isInPlay());
        assertAtLocation(scn.GetLSCard("bay"), scn.GetLSCard("fighter"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("fighter")));
    }
}
