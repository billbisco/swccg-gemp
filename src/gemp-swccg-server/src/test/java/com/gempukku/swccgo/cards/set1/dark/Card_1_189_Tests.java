package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_189_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("blaster", "1_152");
                    put("compactor", "1_125");
                }},
                new HashMap<>() {{
                    put("myo", "1_189");
                    put("thinner", "1_278");
                    put("bossk", "4_92");
                    put("lirin", "2_94");
                    put("trooper", "1_194");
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
    public void MyoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("myo").getBlueprint();

        assertEquals("Myo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ABYSSIN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MyoPowerIsPlusOneWhilePresentWithLirinCarnOrBountyHunter() {
        var scn = GetScenario();
        var myo = scn.GetDSCard("myo");
        var bossk = scn.GetDSCard("bossk");
        var lirin = scn.GetDSCard("lirin");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), myo, trooper);
        assertEquals(3, scn.GetPower(myo));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lirin);
        assertEquals(4, scn.GetPower(myo));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lirin);
        assertEquals(3, scn.GetPower(myo));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bossk);
        assertEquals(4, scn.GetPower(myo));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bossk);
        assertEquals(3, scn.GetPower(myo));
    }

    @Test
    public void MyoRegeneratesToTopOfUsedPileWhenForfeitedInBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var myo = scn.GetDSCard("myo");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), myo, luke, han, chewie);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.DSPayBattleDamageFromCardInPlay(myo);
        assertInZone(Zone.TOP_OF_USED_PILE, myo);
    }

    @Test
    public void MyoRegeneratesToTopOfUsedPileWhenForfeitedBecauseHeWasHit() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var myo = scn.GetDSCard("myo");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), myo, luke);
        scn.AttachCardsTo(luke, blaster);
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(myo);
        scn.PassAllResponses();
        assertTrue(myo.isHit());
        scn.DSPass();
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(myo);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, myo);
    }

    @Test
    public void MyoDoesNotRegenerateWhenLostOutsideBattle() {
        var scn = GetScenario();
        var compactor = scn.GetLSCard("compactor");
        var myo = scn.GetDSCard("myo");
        var thinner = scn.GetDSCard("thinner");

        scn.StartGame();
        scn.MoveLocationToTable(compactor);
        scn.MoveCardsToLocation(compactor, myo);
        scn.MoveCardsToDSHand(thinner);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(thinner);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(myo));
    }
}
