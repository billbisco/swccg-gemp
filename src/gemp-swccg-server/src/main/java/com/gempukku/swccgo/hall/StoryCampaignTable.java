package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.story.StoryState;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.story.StoryCampaignDAO;
import com.gempukku.swccgo.story.StoryCampaigns;

/** Joins the story campaigns to the Hall: opens their games, and tells them how the games ended. */
public final class StoryCampaignTable implements StoryCampaigns.Table {
    private final HallServer _hall;
    private final SwccgCardBlueprintLibrary _library;
    private final SwccgoFormatLibrary _formats;

    private StoryCampaignTable(HallServer hall, SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats) {
        _hall = hall;
        _library = library;
        _formats = formats;
    }

    /** @param dao where campaigns are kept; null to keep them in memory only */
    public static StoryCampaigns connect(HallServer hall, SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats, StoryCampaignDAO dao) {
        final StoryCampaigns campaigns = new StoryCampaigns(dao != null ? dao : new StoryCampaignDAO.InMemory());
        campaigns.setTable(new StoryCampaignTable(hall, library, formats));
        hall.setStoryGameResults(new HallServer.StoryGameResults() {
            @Override
            public void finished(String player, String campaignId, String gameId, boolean won, StoryState state) {
                campaigns.finished(player, campaignId, gameId, won, state);
            }

            @Override
            public void cancelled(String player, String campaignId, String gameId) {
                campaigns.cancelled(player, campaignId, gameId);
            }
        });
        return campaigns;
    }

    @Override
    public String open(StoryCampaigns.GameToOpen game) throws HallException {
        return _hall.createStoryGame(game);
    }

    @Override
    public boolean resume(String player, String campaignId, String gameId) throws HallException {
        return _hall.resumeStoryGame(player, gameId);
    }

    @Override
    public void forget(String gameId) {
        _hall.forgetStoryGame(gameId);
    }

    @Override
    public void checkDeck(String formatCode, SwccgDeck deck) throws StoryCampaigns.StoryException {
        try {
            _formats.getFormat(formatCode).validateDeck(deck);
        } catch (DeckInvalidException exp) {
            throw new StoryCampaigns.StoryException(exp.getMessage());
        }
    }

    private SwccgCardBlueprint blueprint(String blueprintId) {
        return _library.getSwccgoCardBlueprint(blueprintId);
    }

    @Override
    public boolean isCharacter(String blueprintId) {
        SwccgCardBlueprint blueprint = blueprint(blueprintId);
        return blueprint != null && blueprint.getCardCategory() == CardCategory.CHARACTER;
    }

    @Override
    public String titleOf(String blueprintId) {
        SwccgCardBlueprint blueprint = blueprint(blueprintId);
        return blueprint == null ? null : blueprint.getTitle();
    }
}
