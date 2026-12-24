package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_079_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("levitation", "6_79");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("blaster", "1_152");
                    put("other", "1_28");
                    put("saber", "1_155");
                }},
                new HashMap<>() {{
                    put("beaten", "5_163");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("vader", "1_168");
                    put("saber", "1_324");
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
    public void WeaponLevitationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("levitation").getBlueprint();

        assertEquals("Weapon Levitation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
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

    /** Passes responses until Weapon Levitation may be played; says whether it may. */
    private boolean LSGetsToPlayLevitation(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardPlayAvailable(scn.GetLSCard("levitation"));
            if (offeredNow)
            return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void WeaponLevitationUsedTakesWeaponIntoHandFromUsedPile() {
        var scn = GetScenario();
        //test1: only the weapon may be taken
        var levitation = scn.GetLSCard("levitation");
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLSHand(levitation);
        scn.SkipToLSTurn();
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("other"), blaster);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSPlayUsedInterrupt(levitation);
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, blaster));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("other"))); //test1
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        assertInHand(blaster);
        assertTrue(scn.GetLSUsedPile().contains(levitation));
    }

    private VirtualTableScenario BattleInitiated(String character) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("levitation"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSUseCardAction(site, "Initiate battle");
        return scn;
    }

    @Test
    public void WeaponLevitationLostStealsCharacterWeaponWhenBattleWasJustInitiated() {
        var scn = BattleInitiated("luke");
        var levitation = scn.GetLSCard("levitation");
        var rifle = scn.GetDSCard("rifle");
        assertTrue(LSGetsToPlayLevitation(scn));
        scn.LSPlayCard(levitation);
        scn.LSChooseCard(rifle);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), rifle));
        assertInZone(Zone.TOP_OF_LOST_PILE, levitation);
    }

    @Test
    public void WeaponLevitationDoesNotStealWithoutCharacterOfAbilityMoreThanThree() {
        var scn = BattleInitiated("rebel");
        assertFalse(LSGetsToPlayLevitation(scn));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void WeaponLevitationLostCancelsYouAreBeaten() {
        var scn = GetScenario();
        var levitation = scn.GetLSCard("levitation");
        var beaten = scn.GetDSCard("beaten");
        scn.StartGame();
        scn.MoveCardsToLSHand(levitation);
        scn.MoveCardsToDSHand(beaten);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(beaten);
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        assertTrue(LSGetsToPlayLevitation(scn));
        scn.LSPlayLostInterrupt(levitation);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, levitation);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        assertTrue(scn.GetDSLostPile().contains(beaten));
    }
}
