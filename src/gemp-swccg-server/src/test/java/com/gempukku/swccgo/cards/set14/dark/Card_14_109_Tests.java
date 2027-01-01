package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_14_109_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("tantive", "2_73");
                }},
                new HashMap<>() {{
                    put("tactics", "14_109");
                    put("ship", "12_185");
                    put("battery", "12_187");
                    put("devastator", "1_301");
                    put("tatooine", "1_289");
                }},
                20,
                20,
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
    public void TradeFederationTacticsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tactics").getBlueprint();

        assertEquals("Trade Federation Tactics", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TradeFederationTacticsResetsForfeitToZeroForTwoForceWithArmedTradeFederationStarshipThere() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var tactics = scn.GetDSCard("tactics");
        var ship = scn.GetDSCard("ship");
        var battery = scn.GetDSCard("battery");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship, corvette);
        scn.AttachCardsTo(ship, battery);
        scn.MoveCardsToDSHand(tactics);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(tactics, "forfeit");
        scn.DSChooseCard(corvette);
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(corvette));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.SkipToLSTurn();
        assertEquals(8, scn.GetForfeit(corvette));
    }

    @Test
    public void TradeFederationTacticsMayNotResetForfeitWhenTradeFederationStarshipIsUnarmed() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var tactics = scn.GetDSCard("tactics");
        var ship = scn.GetDSCard("ship");
        var battery = scn.GetDSCard("battery");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship, devastator, corvette);
        scn.AttachCardsTo(devastator, battery);
        scn.MoveCardsToDSHand(tactics);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(tactics));
    }

    @Test
    public void TradeFederationTacticsAddsArmorOfTradeFederationStarshipToTotalPower() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var tactics = scn.GetDSCard("tactics");
        var ship = scn.GetDSCard("ship");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        //test1: armor 7
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship, devastator, corvette);
        scn.MoveCardsToDSHand(tactics);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        int power = scn.GetDSTotalPower();
        scn.DSPlayCard(tactics, "total power");
        scn.DSChooseCard(ship);
        scn.PassAllResponses();
        assertEquals(power + 7, scn.GetDSTotalPower()); //test1
    }
}
