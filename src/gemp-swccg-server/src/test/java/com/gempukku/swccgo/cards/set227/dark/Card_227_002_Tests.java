package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_002_Tests {
    private static final StartingSetup DSOutside = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("sith", "217_20");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("door", "2_45");
                    put("trap", "5_55");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>()
                {{
                    put("behind", "227_2");
                    put("sidious", "14_78");
                    put("apprentice", "226_8");
                    put("vader", "1_168");
                    put("works", "216_4");
                    put("cantina", "1_290");
                    put("trooper", "1_194");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                DSOutside,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BehindEverythingStatsAndKeywordsAreCorrect() {
        /**
         * Title: Behind Everything
         * Side: Dark
         * Type: Effect
         * Uniqueness: Unique
         * Destiny: 5
         * Icons: Darth Sidious (persona)|Sidious
         * Lore: Mysterious Sith Master who is manipulating the Trade Federation for his own nefarious ends. Shrouded in mystery, his identity and agenda remain unclear.
         * Game Text: If Revenge Of The Sith on table, deploy on table. While Sidious alone on Coruscant, he adds one
         *              [Dark Side] icon and one [Light Side] icon there. While your apprentice in battle, Blast The
         *              Door, Kid! and It's A Trap! may not be played and, once per battle, may choose a player to
         *              activate 1 Force. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("behind").getBlueprint();

        assertEquals("Behind Everything", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SIDIOUS);
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_27);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BehindEverythingDeploysOnlyWithRevengeOfTheSithOnTable() {
        var scn = GetScenario();

        var behind = scn.GetDSCard("behind");
        var sith = scn.GetDSCard("sith");

        scn.StartGame();

        scn.MoveCardsToDSHand(behind);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(behind));
        scn.MoveCardsToDSSideOfTable(sith);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(behind));
    }

    @Test
    public void BehindEverythingAddsIconsWhereSidiousAloneOnCoruscant() {
        var scn = GetScenario();

        var behind = scn.GetDSCard("behind");
        var sidious = scn.GetDSCard("sidious");
        var trooper = scn.GetDSCard("trooper");
        var works = scn.GetDSCard("works");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();

        scn.MoveLocationToTable(works);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToDSSideOfTable(behind);
        //test1: alone, but not on Coruscant
        scn.MoveCardsToLocation(cantina, sidious);
        assertEquals(2, scn.GetIconCount(cantina, Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(cantina, Icon.LIGHT_FORCE));
        //test2: alone on Coruscant
        scn.MoveCardsToLocation(works, sidious);
        assertEquals(3, scn.GetIconCount(works, Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(works, Icon.LIGHT_FORCE));
        //test3: not alone
        scn.MoveCardsToLocation(works, trooper);
        assertEquals(2, scn.GetIconCount(works, Icon.DARK_FORCE));
        assertEquals(0, scn.GetIconCount(works, Icon.LIGHT_FORCE));
    }

    @Test
    public void BehindEverythingStopsItsATrapWhileYourApprenticeInBattle() {
        var scn = GetScenario();

        var trap = scn.GetLSCard("trap");
        var rebel = scn.GetLSCard("rebel");
        var behind = scn.GetDSCard("behind");
        var apprentice = scn.GetDSCard("apprentice");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(behind);
        scn.MoveCardsToLocation(marketplace, apprentice, rebel);
        scn.MoveCardsToLSHand(trap);
        scn.LSActivateForceCheat(6);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        assertTrue(scn.HasKeyword(apprentice, Keyword.SITH_APPRENTICE));
        PassAllResponsesNeverOffering(scn, trap);
        assertTrue(scn.IsActiveBattle());
        assertInHand(trap);
    }

    @Test
    public void BehindEverythingDoesNotStopItsATrapWithoutApprenticeInBattle() {
        var scn = GetScenario();

        var trap = scn.GetLSCard("trap");
        var rebel = scn.GetLSCard("rebel");
        var behind = scn.GetDSCard("behind");
        var apprentice = scn.GetDSCard("apprentice");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(behind);
        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), apprentice);
        scn.MoveCardsToLocation(marketplace, vader, rebel);
        scn.MoveCardsToLSHand(trap);
        scn.LSActivateForceCheat(6);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        assertTrue(scn.LSCardPlayAvailable(trap));
    }

    @Test
    public void BehindEverythingDoesNotStopBlastTheDoorKidWithoutApprenticeInBattle() {
        var scn = GetScenario();

        var door = scn.GetLSCard("door");
        var luke = scn.GetLSCard("luke");
        var behind = scn.GetDSCard("behind");
        var cantina = scn.GetDSCard("cantina");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToDSSideOfTable(behind);
        scn.MoveCardsToLocation(cantina, vader, luke);
        scn.MoveCardsToLSHand(door);
        scn.LSActivateForceCheat(6);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        assertTrue(scn.LSCardPlayAvailable(door));
    }

    @Test
    public void BehindEverythingStopsBlastTheDoorKidWhileYourApprenticeInBattle() {
        var scn = GetScenario();

        var door = scn.GetLSCard("door");
        var luke = scn.GetLSCard("luke");
        var behind = scn.GetDSCard("behind");
        var cantina = scn.GetDSCard("cantina");
        var vader = scn.GetDSCard("vader");
        var apprentice = scn.GetDSCard("apprentice");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToDSSideOfTable(behind);
        scn.MoveCardsToLocation(cantina, vader, luke, apprentice);
        scn.MoveCardsToLSHand(door);
        scn.LSActivateForceCheat(6);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        PassAllResponsesNeverOffering(scn, door);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInHand(door);
    }

    @Test
    public void BehindEverythingActivatesForceForChosenPlayerOncePerBattle() {
        var scn = GetScenario();

        var rebel = scn.GetLSCard("rebel");
        var behind = scn.GetDSCard("behind");
        var apprentice = scn.GetDSCard("apprentice");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(behind);
        scn.MoveCardsToLocation(marketplace, apprentice, rebel);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        int dsForce = scn.GetDSForcePileCount();
        scn.DSUseCardAction(behind);
        scn.DSChoose("Light");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertEquals(dsForce, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(behind));
    }

    /** Passes every optional response and checks that none of them offered the given card. */
    private void PassAllResponsesNeverOffering(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            var offered = scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId");
            assertFalse(offered != null && offered.contains(String.valueOf(card.getCardId())));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
