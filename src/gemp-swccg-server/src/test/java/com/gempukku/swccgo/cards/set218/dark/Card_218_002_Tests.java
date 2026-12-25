package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_218_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("seal", "218_2");
                    put("dod", "12_110");
                    put("effect", "11_72");
                    put("bridge", "12_164");
                    put("vader", "1_168");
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
    public void SealOffTheBridgeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("seal").getBlueprint();

        assertEquals("Seal Off The Bridge", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_18);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SealOffTheBridgeTakesNeimoidianOrEffectIntoHandForThreeForce() {
        var scn = GetScenario();
        var seal = scn.GetDSCard("seal");
        var dod = scn.GetDSCard("dod");
        var effect = scn.GetDSCard("effect");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToDSHand(seal);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(dod, effect, vader);
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToTopOfDSReserveDeck(dod, effect, vader);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(seal, "Take a Neimoidian or Effect");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(dod);
        scn.PassAllResponses();
        assertInHand(dod);
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void SealOffTheBridgeDeploysBlockadeFlagshipBridgeFromReserveDeck() {
        var scn = GetScenario();
        var seal = scn.GetDSCard("seal");
        var bridge = scn.GetDSCard("bridge");
        scn.StartGame();
        scn.MoveCardsToDSHand(seal);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(bridge);
        scn.DSPlayCard(seal, "Deploy Blockade Flagship: Bridge");
        scn.PassAllResponses();
        scn.DSChooseCard(bridge);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bridge);
    }
}
