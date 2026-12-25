package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Alter & Collateral Damage */
public class Card_214_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "3_32"); // Bacta Tank
                    put("sense", "1_109"); // Sense
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("interrupt", "1_268"); // Set For Stun
                    put("card", "214_1"); // Alter & Collateral Damage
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
    public void AlterAndCollateralDamageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Alter & Collateral Damage", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_II);
            add(Icon.VIRTUAL_SET_14);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    private VirtualTableScenario TargetEffect(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("effect"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
        return scn;
    }
    @Test
    public void AlterAndCollateralDamageCancelsEffectIfDestinyIsLessThanAbility() {
        var scn = TargetEffect(5);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("effect")));
    }
    @Test
    public void AlterAndCollateralDamageDoesNotCancelEffectIfDestinyEqualsAbility() {
        var scn = TargetEffect(6);
        assertTrue(scn.GetLSCard("effect").getZone().isInPlay());
    }

    @Test
    public void AlterAndCollateralDamageCancelsSenseAsUsedInterrupt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("obi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("interrupt"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(0);
        scn.DSPlayCard(scn.GetDSCard("interrupt"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassForceUseResponses();
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("sense"));
        scn.LSChooseCard(scn.GetLSCard("obi"));
        for (int i = 0; i < 30 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("sense")));
    }
    private VirtualTableScenario BattleAgainst(int characters) {
        var scn = GetScenario();
        scn.StartGame();
        var opponents = new PhysicalCardImpl[]{scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetLSCard("leia"), scn.GetLSCard("trooper")};
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        for (int i = 0; i < characters; i++) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), opponents[i]);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        if (!scn.GetDecidingPlayer().equals(scn.DS)) scn.LSPass();
        return scn;
    }
    @Test
    public void AlterAndCollateralDamageMakesOpponentChooseCharacterToBeLostIfDestinyIsLessThanCharacters() {
        var scn = BattleAgainst(4);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("trooper")));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetLSCard("leia"));
    }
    @Test
    public void AlterAndCollateralDamageNeedsFourOpposingCharacters() {
        var scn = BattleAgainst(3);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
    @Test
    public void AlterAndCollateralDamageLosesNoCharacterIfDestinyEqualsCharacters() {
        var scn = BattleAgainst(4);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
    }
}
