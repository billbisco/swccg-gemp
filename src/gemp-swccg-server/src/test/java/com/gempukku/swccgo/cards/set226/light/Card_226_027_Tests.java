package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Something About This Boy */
public class Card_226_027_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "226_27"); // Something About This Boy
                    put("prophecy", "208_14"); // Prophecy Of The Force
                    put("dodonot", "4_21"); // Do, Or Do Not
                    put("business", "210_17"); // Jedi Business
                    put("bay", "1_132"); // Tatooine: Lars' Moisture Farm
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.LSStartingLocation("217_47"), StartingSetup.DSStartingLocation("1_297"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SomethingAboutThisBoyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Something About This Boy", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_26);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Starts the game; the player makes each starting choice in the given order and both decline everything else. */
    private void StartGameChoosing(VirtualTableScenario scn, String player, PhysicalCardImpl... choices) {
        scn.StartGame();
        for (var card : choices) {
            while (!(scn.GetDecidingPlayer().equals(player) && scn.HasCardChoiceAvailable(player, card)))
                scn.PlayerPass(scn.GetDecidingPlayer());
            scn.ChooseCardBPFromSelection(player, card);
        }
        while (!scn.GetCurrentDecision().getText().contains("Activate"))
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test

    public void SomethingAboutThisBoyStartingDeploysProphecyAndTwoEffectsAndLightSideGoesFirst() {

        var scn = GetScenario();
        StartGameChoosing(scn, scn.LS, scn.GetLSCard("card"));
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), scn.GetLSCard("prophecy")));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("dodonot"), scn.GetLSCard("business"));
        //The opening hand is drawn from the Reserve Deck afterward
        assertTrue(List.of(Zone.RESERVE_DECK, Zone.HAND).contains(scn.GetLSCard("card").getZone()));
        assertEquals(scn.LS, scn.GetCurrentPlayer());
    }

    @Test
    public void SomethingAboutThisBoyLostRelocatesProphecyOfTheForceToSite() {
        var scn = GetScenario();
        StartGameChoosing(scn, scn.LS);
        scn.MoveOutOfPlay(scn.GetLSCard("prophecy"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("prophecy"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"), "Relocate");
        scn.LSChooseCard(scn.GetLSCard("bay"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetLSCard("prophecy")));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }
}
