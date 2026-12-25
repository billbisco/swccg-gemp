package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** I Had No Choice */
public class Card_5_119_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("card", "5_119");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IHadNoChoiceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("I Had No Choice", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void IHadNoChoiceDeploysOnlyOnOpponentsGamblerAndCancelsGameText() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.GetLSCard("han").isGameTextCanceled());
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetDSCard("card")));
        assertTrue(scn.GetLSCard("han").isGameTextCanceled());
    }

    @Test
    public void IHadNoChoiceMayUseForceEqualToAbilityToExcludeGamblerFromBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Exclude");
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("han")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
    }

    @Test
    public void IHadNoChoiceMayDeclineToExcludeGambler() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("han")));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
