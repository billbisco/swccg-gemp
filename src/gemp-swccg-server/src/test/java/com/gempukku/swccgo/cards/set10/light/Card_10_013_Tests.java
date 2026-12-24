package com.gempukku.swccgo.cards.set10.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Nar Shaddaa Wind Chimes & •Out Of Somewhere */
public class Card_10_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "10_13"); // Nar Shaddaa Wind Chimes & Out Of Somewhere
                    put("card2", "10_13"); // Nar Shaddaa Wind Chimes & Out Of Somewhere
                    put("arcona", "2_1"); // Arcona
                    put("r1", "1_28"); // Rebel Trooper
                    put("r2", "1_28"); // Rebel Trooper
                    put("r3", "1_28"); // Rebel Trooper
                    put("han", "1_11"); // Han Solo
                    put("figrin", "1_9"); // Figrin D'an
                    put("rebel", "1_28"); // Rebel Trooper
                    put("chewbacca", "2_3"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("sense", "1_267"); // Sense
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NarShaddaaWindChimesOutOfSomewhereStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Nar Shaddaa Wind Chimes & Out Of Somewhere", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** Three of your Rebel Troopers are on table. */
    private VirtualTableScenario GetTrooperScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("r1"), scn.GetLSCard("r2"), scn.GetLSCard("r3"), scn.GetLSCard("han"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(6));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("card2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    private void TargetTrooper(VirtualTableScenario scn, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("card"), "Target non-unique character");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("han")));
        scn.LSChooseCard(scn.GetLSCard("r1"));
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("sense"))); // immune to Sense
        scn.PassAllResponses();
    }

    @Test
    public void NarShaddaaWindChimesRetrievesXForceWhenDestinyIsLessThanX() {
        var scn = GetTrooperScenario();
        TargetTrooper(scn, 2);
        assertEquals(6 - 3, scn.GetLSLostPileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void NarShaddaaWindChimesRetrievesNothingWhenDestinyEqualsX() {
        var scn = GetTrooperScenario();
        TargetTrooper(scn, 3);
        assertEquals(6, scn.GetLSLostPileCount());
    }

    @Test
    public void NarShaddaaWindChimesRetrievesForceOncePerGame() {
        var scn = GetTrooperScenario();
        TargetTrooper(scn, 3);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card2")));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card2"), "Target non-unique character"));
    }

    @Test
    public void NarShaddaaWindChimesTakesANonUniqueAlienIntoHandFromReserveDeck() {
        var scn = GetTrooperScenario();
        var arcona = scn.GetLSCard("arcona");
        scn.MoveCardsToTopOfLSReserveDeck(arcona, scn.GetLSCard("figrin"), scn.GetLSCard("rebel"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Take card into hand");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, arcona));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("figrin"))); // unique alien
        assertFalse(LSMayChoose(scn, scn.GetLSCard("rebel"))); // non-unique Rebel
        scn.LSChooseCard(arcona);
        scn.PassAllResponses();
        assertInHand(arcona);
    }

    /** The opponent, or you, initiates a battle at Marketplace with these Dark Side characters against this Light Side character. */
    private VirtualTableScenario GetBattleScenario(boolean darkInitiates, String light, String... dark) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(light));
        for (var character : dark)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (darkInitiates)
            scn.SkipToDSTurn(Phase.CONTROL);
        else
            scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("chewbacca"));
        if (darkInitiates)
            scn.DSInitiateBattle(site);
        else
            scn.LSInitiateBattle(site);
        scn.PassForceUseResponses();
        return scn;
    }

    private boolean MayReact(VirtualTableScenario scn) {
        assertTrue(scn.IsActiveBattle());
        return scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Deploy character as 'react'");
    }

    @Test
    public void OutOfSomewhereDeploysACharacterFromReserveDeckAsAReactToTheBattle() {
        var scn = GetBattleScenario(true, "r1", "vader"); // 6 > 2 x 1
        var chewbacca = scn.GetLSCard("chewbacca");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Deploy character as 'react'");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, chewbacca));
        scn.LSChooseCard(chewbacca);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), chewbacca);
        assertTrue(scn.IsParticipatingInBattle(chewbacca));
        assertEquals(force - scn.GetDeployCost(chewbacca), scn.GetLSForcePileCount());
    }

    @Test
    public void OutOfSomewhereNeedsOpponentToInitiateWithMoreThanDoubleYourPower() {
        assertTrue(MayReact(GetBattleScenario(true, "han", "vader", "trooper"))); // 7 > 2 x 3
        assertFalse(MayReact(GetBattleScenario(true, "han", "vader"))); // 6 = 2 x 3
        assertFalse(MayReact(GetBattleScenario(false, "han", "vader", "trooper")));
    }
}
