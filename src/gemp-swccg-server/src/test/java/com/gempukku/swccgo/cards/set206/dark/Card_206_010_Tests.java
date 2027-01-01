package com.gempukku.swccgo.cards.set206.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Death Trooper */
public class Card_206_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lwls", "9_90");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "206_10");
                    put("second", "206_10");
                    put("tarkin", "1_179");
                    put("guard", "1_194");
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
    public void DeathTrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Death Trooper", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEATH_TROOPER);
        }});
    }

    /** The number of battle destinies of Dark Side in a battle with a Death Trooper, Grand Moff Tarkin (or a stormtrooper only) and this third character. */
    private int GetDestinies(String leader, String third) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard(leader), scn.GetDSCard(third), scn.GetLSCard("trooper"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.game().getGameState(), scn.DS, false, false);
    }

    @Test
    public void DeathTrooperAddsBattleDestinyAtSameSiteAsTarkinWithoutOtherTroopers() {
        //two Death Troopers are not cumulative
        assertEquals(GetDestinies("tarkin", "guard") + 1, GetDestinies("tarkin", "second"));
        assertEquals(GetDestinies("vader", "guard"), GetDestinies("vader", "second"));
    }

    /** Luke swings at Tarkin and draws 6 for the first destiny. The Death Trooper is at the same site, or elsewhere. Is canceling offered? */
    private boolean IsCancelOffered(VirtualTableScenario scn, boolean here) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("tarkin"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lwls"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("lwls"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tarkin"));
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card")))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void DeathTrooperPlacedInUsedPileCancelsWeaponDestinyTargetingYourLeaderHere() {
        var scn = GetScenario();
        assertTrue(IsCancelOffered(scn, true));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
        assertFalse(scn.GetDSCard("tarkin").isHit());
        assertFalse(IsCancelOffered(GetScenario(), false));
    }
}
