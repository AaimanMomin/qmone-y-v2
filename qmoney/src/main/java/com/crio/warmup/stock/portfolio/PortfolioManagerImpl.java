
package com.crio.warmup.stock.portfolio;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.SECONDS;

import com.crio.warmup.stock.dto.AnnualizedReturn;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.PortfolioTrade;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.crio.warmup.stock.quotes.StockQuotesService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;
import com.crio.warmup.stock.quotes.StockQuotesService;

public class PortfolioManagerImpl implements PortfolioManager {

  private static String token = "df8109fdd82c242ba9f4c25323826a1bb539d247";
  private RestTemplate restTemplate;
  private StockQuotesService stockQuoteService;

  @Deprecated
  protected PortfolioManagerImpl(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

 
  // Caution: Do not delete or modify the constructor, or else your build will break!
  // This is absolutely necessary for backward compatibility

  
  public PortfolioManagerImpl(StockQuotesService stockQuoteService) {
    this.stockQuoteService = stockQuoteService;
  } 


  //TODO: CRIO_TASK_MODULE_REFACTOR
  // 1. Now we want to convert our code into a module, so we will not call it from main anymore.
  //    Copy your code from Module#3 PortfolioManagerApplication#calculateAnnualizedReturn
  //    into #calculateAnnualizedReturn function here and ensure it follows the method signature.
  // 2. Logic to read Json file and convert them into Objects will not be required further as our
  //    clients will take care of it, going forward.

  // Note:
  // Make sure to exercise the tests inside PortfolioManagerTest using command below:
  // ./gradlew test --tests PortfolioManagerTest

  //CHECKSTYLE:OFF

  static double getOpeningPriceOnStartDate(List<Candle> candles) {
    return (candles != null && !candles.isEmpty()) ? candles.get(0).getOpen() : 0.0;
  }


  public static double getClosingPriceOnEndDate(List<Candle> candles) {
    return (candles != null && !candles.isEmpty()) ? candles.get(candles.size() -1).getClose() : 0.0;
  }


  private Comparator<AnnualizedReturn> getComparator() {
    return Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed();
  }

  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Extract the logic to call Tiingo third-party APIs to a separate function.
  //  Remember to fill out the buildUri function and use that.


  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException, StockQuoteServiceException {
        return stockQuoteService.getStockQuote(symbol, from, to);
  }

  protected String buildUri(String symbol, LocalDate startDate, LocalDate endDate) {
       String uriTemplate = "https://api.tiingo.com/tiingo/daily/%s/prices?startDate=%s&endDate=%s&token=%s";
            return String.format(uriTemplate,symbol, startDate, endDate, token);
  }

  @Override
  public List<AnnualizedReturn> calculateAnnualizedReturn(List<PortfolioTrade> portfolioTrades,
      LocalDate endDate) {
    // TODO Auto-generated method stub
    List<AnnualizedReturn> annualizedReturnsList = new ArrayList<>();
    System.out.println(portfolioTrades);
      for(PortfolioTrade trade : portfolioTrades){
        List<Candle> candles;
        try{
          candles = getStockQuote(trade.getSymbol(), trade.getPurchaseDate(), endDate);
        }catch(Exception e){
          candles = new ArrayList<>();
        }
        if(candles.isEmpty()) continue;
        double buyPrice = getOpeningPriceOnStartDate(candles);
        double sellPrice = getClosingPriceOnEndDate(candles);
        double totalReturns = (sellPrice-buyPrice)/buyPrice;
        System.out.println("totalReturns : " + totalReturns);
        double total_num_years =  ChronoUnit.DAYS.between(trade.getPurchaseDate(), endDate) / 365.24;
        double annualizedReturns = Math.pow((1 + totalReturns), (1 / total_num_years)) - 1;
        System.out.println(annualizedReturns);
        annualizedReturnsList.add(new AnnualizedReturn(trade.getSymbol(), annualizedReturns, totalReturns));
      }
      return annualizedReturnsList.stream().sorted(getComparator()).collect(Collectors.toList());
  
  }


  // ¶TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Modify the function #getStockQuote and start delegating to calls to
  //  stockQuoteService provided via newly added constructor of the class.
  //  You also have a liberty to completely get rid of that function itself, however, make sure
  //  that you do not delete the #getStockQuote function.

}
