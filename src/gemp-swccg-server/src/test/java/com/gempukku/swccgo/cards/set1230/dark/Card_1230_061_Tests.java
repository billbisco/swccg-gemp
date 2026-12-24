package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("rifle", "1230_61");
                    put("feltipern", "1_176");
                    put("boba", "5_91");
                    put("trooper", "1_194");
                    put("interrupt", "1_249");
                    put("interrupt2", "1_267");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rifle").getBlueprint();
        assertEquals("Feltipern Trevagg's Stun Rifle", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.WEAPON); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{ add(Keyword.RIFLE); }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WEAPON);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var rifle = scn.GetDSCard("rifle");
        var feltipern = scn.GetDSCard("feltipern");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, feltipern);
        scn.MoveCardsToDSHand(rifle);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(rifle));
        scn.DSPlayCard(rifle);
        scn.DSChooseCard(feltipern);
        scn.PassAllResponses();
        assertEquals(feltipern, rifle.getAttachedTo());
    }

    private int ForceUsedToDeployOn(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("feltipern"), scn.GetDSCard("boba"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("rifle"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard(character));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(character), scn.GetDSCard("rifle")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void FeltipernTrevaggsStunRifleDeploysFreeOnFeltipernAndForOneOnYourBountyHunter() {
        assertEquals(0, ForceUsedToDeployOn("feltipern"));
        assertEquals(1, ForceUsedToDeployOn("boba"));
    }

    private VirtualTableScenario Fire(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("boba"), scn.GetDSCard("rifle"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("interrupt"), scn.GetDSCard("trooper"), scn.GetDSCard("interrupt2"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(1);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void FeltipernTrevaggsStunRifleCapturesAndMayTakeInterruptFromLostPileIntoHand() {
        // Luke has defense value 4: 3 + 2 is more
        var scn = Fire(3);
        scn.DSChooseSeizeCaptive();
        for (int i = 0; i < 10 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("rifle"), "Take Interrupt")); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        var lostPile = new ArrayList<>(scn.gameState().getLostPile(scn.DS));
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Take Interrupt");
        scn.PassAllResponses();
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("interrupt"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("interrupt"));
        assertTrue(scn.GetLSCard("luke").isCaptive());
        // The Lost Pile is not reshuffled
        lostPile.remove(scn.GetDSCard("interrupt"));
        assertEquals(lostPile, scn.gameState().getLostPile(scn.DS));
    }

    @Test
    public void FeltipernTrevaggsStunRifleMissesWhenDestinyPlusTwoIsNotMoreThanDefenseValue() {
        var scn = Fire(2);
        assertFalse(scn.GetLSCard("luke").isCaptive());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("interrupt"));
        assertTrue(scn.IsActiveBattle());
    }
}
