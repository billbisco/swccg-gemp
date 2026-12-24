package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1106_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leiaof", "1106_14");
                    put("leia", "1_17");
                    put("dodonna", "1_10");
                    put("obiwan", "1_21");
                    put("trooper", "1_28");
                    put("momaw", "1_20");
                    put("padme", "11_8");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("moe", "12_97");
                }},
                10, 10,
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
    public void LeiaOfAlderaanStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leiaof").getBlueprint();

        assertEquals("Leia Of Alderaan", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LeiaOfAlderaanDeploysOnLeia() {
        var scn = GetScenario();
        var leiaof = scn.GetLSCard("leiaof");
        var leia = scn.GetLSCard("leia");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, leia);
        scn.AttachCardsTo(leia, leiaof);
        assertInZone(Zone.ATTACHED, leiaof);
        assertEquals(leia, leiaof.getAttachedTo());
    }

    private VirtualTableScenario withLeiaOfAlderaanAtYourSite() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.AttachCardsTo(leia, scn.GetLSCard("leiaof"));
        return scn;
    }

    @Test
    public void LeiaOfAlderaanDeploysOnlyOnLeia() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia, scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leiaof"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("leiaof"));
        assertTrue(scn.LSHasCardChoiceAvailable(leia));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("obiwan")));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(leia, scn.GetLSCard("leiaof")));
    }

    @Test
    public void LeiaOfAlderaanYourUniqueRebelDeploysForOneLessToSameLocationOnly() {
        var scn = withLeiaOfAlderaanAtYourSite();
        var dodonna = scn.GetLSCard("dodonna");
        scn.MoveCardsToLSHand(dodonna);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(dodonna);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void LeiaOfAlderaanOtherCharactersDoNotDeployForLess() {
        var scn = withLeiaOfAlderaanAtYourSite();
        scn.MoveCardsToLSHand(scn.GetLSCard("momaw"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("momaw")));
    }

    private float immunity(VirtualTableScenario scn, String key) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard(key));
    }

    @Test
    public void LeiaOfAlderaanRaisesImmunityToAttritionOfYourUniqueRebelsAtSameLocation() {
        var scn = withLeiaOfAlderaanAtYourSite();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        //test1: at another location
        assertEquals(5, immunity(scn, "obiwan"), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetLSCard("dodonna"));
        //test2: at same location
        assertEquals(6, immunity(scn, "obiwan"), scn.epsilon);
        assertEquals(3, immunity(scn, "leia"), scn.epsilon);
        //test3: a unique Rebel without immunity does not gain it
        assertEquals(0, immunity(scn, "dodonna"), scn.epsilon);
    }

    @Test
    public void LeiaOfAlderaanDarkSideRepublicCharactersDeployPlusTwoAndForfeitMinusTwo() {
        var scn = withLeiaOfAlderaanAtYourSite();
        var moe = scn.GetDSCard("moe");
        var padme = scn.GetLSCard("padme");
        scn.MoveCardsToDSHand(moe);
        scn.MoveCardsToLSHand(padme);
        assertEquals(4, scn.GetDeployCost(moe));
        assertEquals(2, scn.GetDeployCost(padme));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), moe, padme);
        assertEquals(3, scn.GetForfeit(moe));
        assertEquals(5, scn.GetForfeit(padme));
    }

    @Test
    public void LeiaOfAlderaanDoesNotAffectDarkImperials() {
        var scn = withLeiaOfAlderaanAtYourSite();
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        assertEquals(vader.getBlueprint().getForfeit(), scn.GetForfeit(vader), scn.epsilon);
    }
}
